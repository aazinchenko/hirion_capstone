package ch.hirion.journey;

import ch.hirion.support.BaseTest;
import ch.hirion.support.TestUser;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * Deletes the disposable journey user (change add-user-journey, tasks 1.1 / 1.2, design.md "Cleanup").
 * HUMAN-OWNED: denied to the agent in .claude/settings.json, so the guard below cannot be weakened.
 *
 * <p>Two entry points share deleteUser(): before the suite it removes a user left by an interrupted run
 * (Ctrl+C skips @AfterSuite), after the suite it removes this run's user, even when tests failed.
 *
 * <p>"Deleted" has one proof only: after the click on "Delete" the site answers the password that worked a
 * moment ago with "Invalid login credentials". The toast and the redirect to "/" are logged, not trusted.
 */
public class JourneyCleanup {

  /** DEL-01: the only accounts this class may ever delete. Same pattern as TestUser.QA_EMAIL. */
  static final Pattern GUARD = Pattern.compile("\\+hirion-qa-\\d+@");

  /** "Delete" is clicked at most this many times. */
  private static final int MAX_DELETES = 3;
  /** The server may need longer than the 15 s of the first version; closing the page early can stop it. */
  private static final int DELETE_TIMEOUT_MS = 45_000;
  private static final String DELETED = "Your account has been deleted.";
  private static final String NOT_DELETED = "Could not delete your account.";
  private static final String REJECTED = "Invalid login credentials";

  @BeforeSuite(alwaysRun = true)
  public void deleteLeftoverUser() {
    TestUser.load().ifPresent(user -> {
      log("leftover state from an earlier run: " + user.email + " (accountCreated=" + user.accountCreated + ")");
      deleteUser(user);
    });
  }

  @AfterSuite(alwaysRun = true)
  public void deleteRunUser() {
    TestUser.load().ifPresent(user -> {
      log("deleting this run's user: " + user.email + " (accountCreated=" + user.accountCreated + ")");
      deleteUser(user);
    });
  }

  void deleteUser(TestUser user) {
    // 1. Guard first: nothing is opened or touched for an email outside the QA pattern.
    if (user.email == null || !GUARD.matcher(user.email).find()) {
      throw new IllegalStateException("Refusing to delete a non-test account: " + user.email);
    }
    try (Playwright pw = Playwright.create()) {
      Browser browser = pw.chromium().launch();
      if (!deleteAndProve(browser, user)) {
        log("sign-in failed and the account was never submitted: removing the state file only");
        TestUser.deleteState();
        return;
      }
    }
    // 4. Nothing of this user stays on disk (plan DEL-04).
    TestUser.deleteState();
    deleteQuietly(".auth/user.json");
  }

  /**
   * Signs in and deletes until the site rejects the password (plan DEL-03). Returns false when no account
   * was ever submitted; throws, with the state file kept, when the deletion is not proven.
   */
  private boolean deleteAndProve(Browser browser, TestUser user) {
    String password = null; // the one that signed in: only its rejection proves anything
    int deletes = 0;
    String last = "nothing tried";
    // One sign-in before each delete, one after the last, one spare for an unclear answer.
    for (int round = 1; round <= MAX_DELETES + 2; round++) {
      // 2. Sign in with the current password, then with the pending one (SET-5 may have changed it).
      SignIn signIn = signIn(browser, user.email, password != null ? password : user.currentPassword);
      if (signIn.page != null && password == null) {
        password = user.currentPassword;
      } else if (signIn.page == null && password == null && user.pendingPassword != null) {
        SignIn pending = signIn(browser, user.email, user.pendingPassword);
        if (pending.page != null) {
          password = user.pendingPassword;
        }
        signIn = new SignIn(pending.page, signIn.rejected && pending.rejected);
      }
      if (signIn.page == null) {
        if (deletes > 0 && signIn.rejected) {
          log("deleted: " + user.email + " no longer signs in (Delete clicked " + deletes + "x)");
          return true;
        }
        if (!user.accountCreated && !user.submitted) {
          return false;
        }
        if (signIn.rejected) {
          throw new IllegalStateException("Could not sign in to delete " + user.email
                + " -- delete it by hand; state kept in " + TestUser.STATE);
        }
        last += "; then sign-in gave no clear answer";
        continue;
      }
      if (deletes == MAX_DELETES) {
        break;
      }
      // 3. Settings > Security > "Delete account" > confirm "Delete" (texts: proposal Open question 2).
      deletes++;
      last = clickDelete(signIn.page);
      log("delete " + deletes + "/" + MAX_DELETES + ": " + last);
      signIn.page.context().close();
    }
    throw new IllegalStateException("Deletion of " + user.email + " is not proven after " + deletes
          + " click(s) on Delete; last answer: " + last + " -- check it by hand; state kept in " + TestUser.STATE);
  }

  /** Clicks through the dialog and returns what the site answered; never throws for a site problem. */
  private String clickDelete(Page page) {
    AtomicBoolean clicked = new AtomicBoolean();
    page.onResponse(response -> { // method, path and status only: bodies and headers can hold tokens
      if (clicked.get() && !"GET".equals(response.request().method())) {
        log("  " + response.request().method() + " " + URI.create(response.url()).getPath() + " -> "
              + response.status());
      }
    });
    try {
      open(page, "/settings?section=security");
      page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Delete account").setExact(true))
            .click();
      Locator dialog = page.getByRole(AriaRole.DIALOG).or(page.getByRole(AriaRole.ALERTDIALOG));
      dialog.waitFor();
      log("dialog: " + dialog.innerText().replace('\n', ' '));
      clicked.set(true);
      dialog.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Delete").setExact(true))
            .click();
      Locator answer = toast(page, DELETED).or(toast(page, NOT_DELETED)).first();
      answer.waitFor(new Locator.WaitForOptions().setTimeout(DELETE_TIMEOUT_MS));
      return "the site says \"" + answer.innerText().replace('\n', ' ') + "\"";
    } catch (TimeoutError noAnswer) {
      return "no answer in time at " + URI.create(page.url()).getPath() + "; page says: " + firstLine(page);
    } catch (PlaywrightException e) {
      return "browser error: " + e.getMessage().lines().findFirst().orElse("");
    }
  }

  private static Locator toast(Page page, String text) {
    return page.getByRole(AriaRole.REGION, new Page.GetByRoleOptions().setName(Pattern.compile("^Notifications")))
          .getByRole(AriaRole.LISTITEM).filter(new Locator.FilterOptions().setHasText(text));
  }

  /** page: signed in, on /dashboard. rejected: the site refused the password. Neither: no clear answer. */
  private record SignIn(Page page, boolean rejected) {}

  /** Signs in on a fresh context. */
  private SignIn signIn(Browser browser, String email, String password) {
    if (password == null) {
      return new SignIn(null, true);
    }
    BrowserContext context = browser.newContext(new Browser.NewContextOptions().setBaseURL(BaseTest.BASE_URL));
    context.setDefaultTimeout(15_000);
    Page page = context.newPage();
    boolean rejected = false;
    try {
      open(page, "/login");
      page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(email);
      page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true)).fill(password);
      page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in").setExact(true)).click();
      Locator refusal = toast(page, REJECTED);
      page.waitForCondition(() -> onDashboard(page) || refusal.count() > 0,
            new Page.WaitForConditionOptions().setTimeout(20_000));
      if (onDashboard(page)) {
        return new SignIn(page, false);
      }
      rejected = true;
      log("sign-in refused: " + REJECTED);
    } catch (PlaywrightException unclear) {
      log("sign-in gave no clear answer: " + unclear.getMessage().lines().findFirst().orElse(""));
    }
    context.close();
    return new SignIn(null, rejected);
  }

  private static boolean onDashboard(Page page) {
    return URI.create(page.url()).getPath().startsWith("/dashboard");
  }

  private static void open(Page page, String path) {
    page.navigate(path, new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
          .setTimeout(30_000));
    page.waitForFunction("() => !('$_TSR' in window)", null,
          new Page.WaitForFunctionOptions().setTimeout(30_000));
  }

  private static String firstLine(Page page) {
    String text = page.locator("html").innerText(); // locator-exception: <html>, whole page text for the log
    return text.length() > 300 ? text.substring(0, 300).replace('\n', ' ') + "..." : text.replace('\n', ' ');
  }

  private static void deleteQuietly(String path) {
    try {
      Files.deleteIfExists(Paths.get(path));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void log(String message) {
    System.out.println("[JourneyCleanup] " + message);
  }
}
