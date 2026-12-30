package ch.hirion.journey;

import ch.hirion.support.PremiumAccountTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.opentest4j.AssertionFailedError;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Group PREM: /dashboard and / of the owner-granted Premium account (session from PremiumSignInTest.prem15),
 * openspec/specs/premium-trial.
 *
 * <p>The account is permanent, so every check is relative to its current state (counts before / after) and the job
 * saved by PREM-5 is unsaved again (prem5_unsave). Read-only checks run first (priorities 103-107), the AI dialogs next
 * (PremiumAiTest, 108-110), then save (111), save rate (112), unsave (113), and the irreversible PREM-6/7 (114-115)
 * only with -Dqa.feedActions=true. Since the new layout (2026-12) a job is an entry of the list "Job matches" and the
 * actions belong to the selected job next to the list; at first the first entry is selected. The page also holds the
 * phone cards, hidden by CSS, so jobs are counted only by role inside that list. When the feed has no job left for an
 * action, the test is skipped, not failed. Never clicked: "View job" (opens the employer's site), the AI
 * buttons (only PremiumAiTest), "Save preferences", anything in Settings.
 */
@Epic("User journey")
@Feature("premium-trial")
public class PremiumDashboardTest extends PremiumAccountTest {

  private static final Pattern DASHBOARD_URL = Pattern.compile("/dashboard([?#].*)?$");
  /** Shown once, for the selected job. */
  private static final List<String> JOB_ACTIONS =
        List.of("View job", "Tailor my CV", "Write Cover Letter", "Help me stand out", "Applied", "Not relevant");
  private static final String REMOVE_EXTERNAL = "Remove this external job (does not affect your matches)";
  private static final Pattern MATCH_SCORE = Pattern.compile("\\d+% match");
  private static final List<String> GATE_TEXTS = List.of("This feature is not available for free plans.",
        "This feature is available on Premium.", "Unlock Hirion Premium");
  private static final List<String> ANALYTICS_TEXTS = List.of("Your performance", "Swiss market intelligence",
        "Positioning & opportunity", "Total active jobs", "Avg match score", "Save rate", "Jobs in feed");
  /** The line above the Applied list; it is there only after the list has loaded. */
  private static final Pattern APPLIED_LOADED = Pattern.compile("^Applied\\s*\u00b7\\s*\\d+$");
  /** Text of the sidebar link: the counter is there only after the saved jobs have loaded. */
  private static final Pattern SAVED_LINK = Pattern.compile("^Saved\\s*(\\d+)$");
  private static final DateTimeFormatter APPLIED_DAY = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
  private static final ZoneId ZURICH = ZoneId.of("Europe/Zurich");
  /**
   * PREM-5 to PREM-7: the calls that save, unsave, apply and dismiss a job, told apart by the name of their parameter. Other calls look the same
   * from outside: opening a list also loads the text of the selected job by a POST, and waiting for that answer let the
   * test reload before the job was unsaved (CI 2026-12-29). The id after /_serverFn/ changes with every deploy.
   */
  private static final Predicate<Response> SAVE_CALL = serverCall("\"job\"");
  private static final Predicate<Response> UNSAVE_CALL = serverCall("\"jobId\"");
  private static final Predicate<Response> APPLIED_CALL = serverCall("\"via\"");
  private static final Predicate<Response> DISMISS_CALL = serverCall("\"reason\"");
  /** PREM-6: open Applied up to this many times, 15 s each (its list is cached 30 s, D21). */
  private static final int APPLIED_ATTEMPTS = 3;
  /** PREM-6/7 cannot be undone on the site: only on a manual run (human decision 2026-11-10). */
  private static final boolean FEED_ACTIONS = Boolean.getBoolean("qa.feedActions");
  /** Set by PREM-5 for PREM-9 and the unsave step: saved jobs before the save, and the title of the saved job. */
  private static int savedBefore = -1;
  private static String savedTitle;
  private static final LocatorAssertions.IsVisibleOptions FEED_LOADED =
        new LocatorAssertions.IsVisibleOptions().setTimeout(60_000);
  private static final LocatorAssertions.IsVisibleOptions SLOW =
        new LocatorAssertions.IsVisibleOptions().setTimeout(30_000);
  /**
   * Analytics shows only grey boxes, no title, until the server has computed all figures (site code). In CI on
   * 2026-12-29 and 30 that took about 20 s to more than 30 s; the slowness itself is a candidate defect.
   */
  private static final LocatorAssertions.IsVisibleOptions ANALYTICS_COMPUTED =
        new LocatorAssertions.IsVisibleOptions().setTimeout(90_000);
  private static final LocatorAssertions.HasCountOptions SETTLED =
        new LocatorAssertions.HasCountOptions().setTimeout(15_000);

  // PREM-3

  @Story("PREM-3 The Premium Job Feed shows job cards instead of the teaser")
  @Test(priority = 103, dependsOnGroups = "premium", description = "PREM-3 Job cards after the activation")
  public void prem3_jobCardsInsteadOfTeaser() {
    openDashboard();
    // The permanent account can run out of jobs (PREM-6/7 remove them for good; CI 2026-11-10 21:21 UTC had none),
    // then the feed says "No new matches right now" (site code).
    assertThat(jobs().first().or(emptyFeed())).isVisible(FEED_LOADED);
    assertThat(role(AriaRole.HEADING, "Let Hirion scan the job market for you")).hasCount(0);
    assertThat(main().getByRole(AriaRole.HEADING, new Locator.GetByRoleOptions()
          .setName(Pattern.compile("^We found")))).hasCount(0);
    int n = jobs().count();
    if (n == 0) {
      throw new SkipException("the Premium feed is empty (\"No new matches right now\"): no job to check;"
            + " new matches arrive daily");
    }
    assertThat(main().getByText(n + " jobs found for you", exactText())).isVisible();
    assertThat(main().getByRole(AriaRole.BUTTON, exactName("Tailor my CV"))).hasCount(1);
  }

  // PREM-4

  @Story("PREM-4 Every job card offers all Premium actions")
  @Test(priority = 104, dependsOnGroups = "premium", description = "PREM-4 Card actions")
  public void prem4_cardActions() {
    int n = openFeedWithJobs();
    assertThat(jobs().getByRole(AriaRole.BUTTON, exactName("Save"))).hasCount(n);
    // An external job may have no score.
    Locator ownJobs = jobs().filter(new Locator.FilterOptions().setHasNot(
          page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(REMOVE_EXTERNAL).setExact(true))));
    assertThat(ownJobs.filter(new Locator.FilterOptions().setHasText(MATCH_SCORE))).hasCount(ownJobs.count());
    for (String action : JOB_ACTIONS) {
      assertThat(main().getByRole(AriaRole.BUTTON, exactName(action))).hasCount(1);
    }
    assertThat(main().getByRole(AriaRole.BUTTON, exactName("Hide"))).hasCount(0);
  }

  // PREM-8

  @Story("PREM-8 Analytics is unlocked for the Premium trial")
  @Test(priority = 105, dependsOnGroups = "premium", description = "PREM-8 Analytics without the gate")
  public void prem8_analyticsWithoutGate() {
    openAnalytics();
    for (String text : ANALYTICS_TEXTS) {
      assertThat(main().getByText(text, new Locator.GetByTextOptions().setExact(true)).first()).isVisible();
    }
    for (String gate : GATE_TEXTS) {
      assertThat(main().getByText(gate, exactText())).hasCount(0);
    }
  }

  @Story("PREM-8 Analytics is unlocked for the Premium trial")
  @Test(priority = 106, dependsOnGroups = "premium",
        description = "PREM-8 Analytics tab has no Pro badge")
  public void prem8_analyticsTabHasNoProBadge() {
    openDashboard();
    // The accessible name is always "Analytics", so the text is checked: a badge would be part of it.
    assertThat(sidebarLink("Analytics")).hasText(Pattern.compile("^Analytics$"),
          new LocatorAssertions.HasTextOptions().setTimeout(30_000));
  }

  // PREM-10

  @Story("PREM-10 The home page hides the pricing for a Premium user")
  @Test(priority = 107, dependsOnGroups = "premium", description = "PREM-10 Home page of a Premium user")
  public void prem10_homeWithoutPricing() {
    open("/");
    Locator dashboardLink = page.getByRole(AriaRole.BANNER).getByRole(AriaRole.LINK, exactName("Home"));
    assertThat(dashboardLink).hasAttribute("href", "/dashboard"); // also proves the page knows the session
    assertThat(page.locator("#pricing")).hasCount(0); // locator-exception: section anchor #pricing
  }

  // PREM-5 (the actions below change the feed and run last)

  @Story("PREM-5 Save moves a job to Saved")
  @Test(priority = 111, dependsOnGroups = "premium", description = "PREM-5 Save a job")
  public void prem5_saveMovesJobToSaved() {
    int n = openFeedWithJobs();
    savedTitle = selectFirstJob();
    savedBefore = savedCount(); // opens Saved
    int sameTitleBefore = jobsWithTitle(savedTitle).count(); // 0 unless a job with the same title is already saved
    openFeed();
    assertThat(jobs()).hasCount(n, SETTLED);
    Locator first = jobs().first();
    assertThat(first.getByText(savedTitle, exactText())).isVisible(); // still the same first job
    // The site shows the saved job at once and stores it by a POST /_serverFn/<id> afterwards (site code). Wait for
    // that answer: in CI 2026-10-30 the next test reloaded too early and the server had 0 saved jobs (PREM-9).
    Response saved = page.waitForResponse(SAVE_CALL,
          () -> first.getByRole(AriaRole.BUTTON, exactName("Save")).click());
    Assert.assertTrue(saved.ok(), "saving the job answered " + saved.status() + " " + saved.statusText());
    assertThat(jobs()).hasCount(n - 1, SETTLED);
    openSection("Saved");
    assertThat(jobs()).hasCount(savedBefore + 1, SETTLED);
    assertThat(jobsWithTitle(savedTitle)).hasCount(sameTitleBefore + 1, SETTLED);
    // After a reload the list comes from the server, not from the page's cache.
    openDashboard();
    Assert.assertEquals(savedCount(), savedBefore + 1, "saved jobs after a reload");
  }

  // PREM-9

  @Story("PREM-9 Save rate counts saved jobs")
  @Test(priority = 112, dependsOnMethods = "prem5_saveMovesJobToSaved", description = "PREM-9 Save rate after one save")
  public void prem9_saveRateAfterOneSave() {
    openDashboard();
    int saved = savedCount();
    Assert.assertTrue(saved >= 1, "no job in Saved after PREM-5");
    openAnalytics();
    // The figures render as 0 until the saved jobs and the feed have loaded (site code: rate = saved > 0 && total > 0
    // ? round(saved / (saved + feed) * 100) : 0). With at least one saved job the loaded rate is > 0, so wait for that
    // first; reading too early gave "0 jobs in feed, 0%" in a CI run on 2026-10-25.
    try {
      page.waitForFunction("(label) => { " + KPI_FN + " const t = kpi(label); return t !== null && /[1-9]/.test(t); }",
            "Save rate", new Page.WaitForFunctionOptions().setTimeout(30_000));
    } catch (RuntimeException notLoaded) {
      Assert.fail("Save rate stayed 0 for 30 s with " + saved + " saved jobs (Jobs in feed: "
            + kpiNumber("Jobs in feed") + ")");
    }
    int feed = kpiNumber("Jobs in feed");
    int expected = (int) Math.round(100.0 * saved / (saved + feed));
    Assert.assertEquals(kpiNumber("Save rate"), expected,
          "Save rate with " + saved + " saved jobs and " + feed + " jobs in feed (round(100 x S / (S + F)))");
  }

  // PREM-5, second scenario: the permanent account gets its state back

  @Story("PREM-5 Save moves a job to Saved")
  @Test(priority = 113, dependsOnMethods = "prem5_saveMovesJobToSaved", description = "PREM-5 Unsave a job")
  public void prem5_unsaveRestoresSaved() {
    openDashboard();
    int before = savedCount(); // leaves Saved open
    Locator mine = jobsWithTitle(savedTitle);
    int sameTitle = mine.count();
    Assert.assertTrue(sameTitle >= 1, "the job saved by PREM-5 is not in Saved");
    Response unsaved = page.waitForResponse(UNSAVE_CALL,
          () -> mine.first().getByRole(AriaRole.BUTTON, exactName("Saved")).click());
    Assert.assertTrue(unsaved.ok(), "unsaving the job answered " + unsaved.status() + " " + unsaved.statusText());
    assertThat(jobs()).hasCount(before - 1, SETTLED);
    assertThat(jobsWithTitle(savedTitle)).hasCount(sameTitle - 1, SETTLED);
    openDashboard();
    Assert.assertEquals(savedCount(), savedBefore,
          "Saved does not have its count from before PREM-5 again");
  }

  // PREM-6

  @Story("PREM-6 Already applied moves a job to Applied")
  @Test(priority = 114, dependsOnGroups = "premium", description = "PREM-6 Mark a job as applied")
  public void prem6_alreadyAppliedMovesJobToApplied() {
    requireFeedActions();
    int n = openFeedWithJobs();
    String title = selectFirstJob();
    // The day before is accepted for a run at midnight.
    LocalDate today = LocalDate.now(ZURICH);
    // No Pattern.quote: the browser does not know \\Q...\\E, and a date like "Dec 29, 2026" needs no quoting.
    Pattern appliedToday = Pattern.compile("^Applied (" + today.format(APPLIED_DAY) + "|"
          + today.minusDays(1).format(APPLIED_DAY) + ")$");
    int before = appliedCount(); // the permanent account already has applied jobs
    openFeed();
    assertThat(jobs()).hasCount(n, SETTLED);
    Assert.assertEquals(selectFirstJob(), title, "the first job of the feed changed");
    Response applied = page.waitForResponse(APPLIED_CALL,
          () -> main().getByRole(AriaRole.BUTTON, exactName("Applied")).click());
    Assert.assertTrue(applied.ok(), "marking the job as applied answered " + applied.status());
    assertThat(jobs()).hasCount(n - 1, SETTLED);
    // The job leaves the feed at once, the applied record is saved later, and Applied caches its own list for 30 s
    // (site code, candidate D21). Reopening /dashboard drops that cache, so every try starts with a reload (CI
    // 2026-10-30 failed on the first click).
    int after = before;
    for (int attempt = 1; attempt <= APPLIED_ATTEMPTS && after != before + 1; attempt++) {
      openDashboard();
      appliedCount();
      try {
        assertThat(jobs()).hasCount(before + 1, SETTLED);
      } catch (AssertionFailedError notYet) {
        // the page read the list before the server stored the applied job: reload and look again
      }
      after = jobs().count();
    }
    Assert.assertEquals(after, before + 1, "jobs in Applied after " + APPLIED_ATTEMPTS + " tries");
    // The date is shown for the selected job only (the phone cards hold the dates of all jobs, hidden).
    jobsWithTitle(title).first().getByRole(AriaRole.BUTTON).first().click();
    assertThat(main().getByText(appliedToday).filter(new Locator.FilterOptions().setVisible(true))).isVisible(SLOW);
  }

  // PREM-7

  @Story("PREM-7 Not relevant removes a job from the feed")
  @Test(priority = 115, dependsOnGroups = "premium", description = "PREM-7 Dismiss a job")
  public void prem7_notRelevantRemovesJob() {
    requireFeedActions();
    int n = openFeedWithJobs();
    Response dismissed = page.waitForResponse(DISMISS_CALL,
          () -> main().getByRole(AriaRole.BUTTON, exactName("Not relevant")).click());
    Assert.assertTrue(dismissed.ok(), "dismissing the job answered " + dismissed.status());
    assertThat(jobs()).hasCount(n - 1, SETTLED);
  }

  // ---------------------------------------------------------------------------------------------
  // Helpers. None of them clicks "View job" or an AI button.

  private static Predicate<Response> serverCall(String parameter) {
    return r -> "POST".equals(r.request().method()) && r.url().contains("/_serverFn/")
          && r.request().postData() != null && r.request().postData().contains(parameter);
  }

  private void openDashboard() {
    open("/dashboard");
    assertThat(page).hasURL(DASHBOARD_URL);
  }

  /** Opens the Job Feed and returns the number of jobs; skips the test when no job is left (design.md). */
  private int openFeedWithJobs() {
    openDashboard();
    assertThat(jobs().first().or(emptyFeed())).isVisible(FEED_LOADED);
    int n = jobs().count();
    if (n == 0) {
      throw new SkipException("no job left in the Premium feed for this action");
    }
    return n;
  }

  /** PREM-6/7 change the permanent account for good: only on a manual run with -Dqa.feedActions=true. */
  private static void requireFeedActions() {
    if (!FEED_ACTIONS) {
      throw new SkipException("\"Already applied\" / \"Not relevant\" run only with -Dqa.feedActions=true"
            + " (cannot be undone on the permanent Premium account)");
    }
  }

  /** The aria-label is the name alone, so the counters ("Saved 3") are not part of it. */
  private Locator sidebarLink(String name) {
    return page.getByRole(AriaRole.NAVIGATION, new Page.GetByRoleOptions().setName("Account menu").setExact(true))
          .getByRole(AriaRole.LINK, exactName(name));
  }

  private void openSection(String name) {
    sidebarLink(name).click();
    assertThat(h1(name)).isVisible(SLOW);
  }

  private void openFeed() {
    sidebarLink("Job Feed").click();
    assertThat(h1("Your job matches")).isVisible(SLOW);
  }

  /**
   * Opens Saved and returns the number of saved jobs. The page says "No saved jobs yet" while nothing has loaded, so
   * the counter in the sidebar, which appears only with the loaded list, is waited for first.
   */
  private int savedCount() {
    Locator link = sidebarLink("Saved");
    assertThat(link).hasText(SAVED_LINK, new LocatorAssertions.HasTextOptions().setTimeout(30_000));
    Matcher m = SAVED_LINK.matcher(link.innerText().trim());
    Assert.assertTrue(m.find(), "no counter in the sidebar link \"Saved\"");
    int saved = Integer.parseInt(m.group(1));
    openSection("Saved");
    assertThat(jobs()).hasCount(saved, SETTLED);
    return saved;
  }

  /** Opens Applied, waits until its own list has loaded and returns the number of applied jobs. */
  private int appliedCount() {
    openSection("Applied");
    assertThat(main().getByText(APPLIED_LOADED)).isVisible(SLOW);
    return jobs().count();
  }

  private Locator emptyFeed() {
    return main().getByText("No new matches right now", exactText());
  }

  /** The entries of the job list, the same in Job Feed, Saved and Applied. */
  private Locator jobs() {
    return main().getByRole(AriaRole.LIST, exactName("Job matches")).getByRole(AriaRole.LISTITEM);
  }

  private Locator jobsWithTitle(String title) {
    return jobs().filter(new Locator.FilterOptions().setHas(
          page.getByText(title, new Page.GetByTextOptions().setExact(true))));
  }

  /**
   * Selects the first job and returns its title: the first line of the entry after the one-letter company icon. The
   * title must also be the heading of the selected job.
   */
  private String selectFirstJob() {
    Locator entry = jobs().first().getByRole(AriaRole.BUTTON).first();
    entry.click();
    String title = entry.innerText().lines().map(String::trim).filter(line -> line.length() > 1).findFirst()
          .orElseThrow(() -> new AssertionError("the first job has no title"));
    assertThat(main().getByRole(AriaRole.HEADING, exactName(title)).first()).isVisible();
    return title;
  }

  private void openAnalytics() {
    openDashboard();
    openSection("Analytics");
    assertThat(main().getByText("Your performance", exactText())).isVisible(ANALYTICS_COMPUTED);
  }

  /**
   * Read in the browser: the number of the analytics figure labelled exactly {@code label}, e.g. "Jobs in feed 3"
   * -> 3, "Save rate 33%" -> 33. The figure has no own role or label, so the label's nearest block with a digit is
   * read.
   */
  private int kpiNumber(String label) {
    Object text = page.evaluate("(label) => { " + KPI_FN + " return kpi(label); }", label);
    Assert.assertNotNull(text, "no figure next to \"" + label + "\"");
    Matcher m = Pattern.compile("([\\d,]+)").matcher(text.toString());
    Assert.assertTrue(m.find(), "no number next to \"" + label + "\": " + text);
    return Integer.parseInt(m.group(1).replace(",", ""));
  }

  /**
   * Browser-side helper for kpiNumber and PREM-9: text of the nearest block around the leaf labelled exactly
   * {@code label} that holds a digit, e.g. "33%" for "Save rate"; null when the label is not on the page.
   */
  private static final String KPI_FN = "function kpi(label) {"
        + " const main = document.querySelector('main'); if (!main) return null;"
        + " const el = [...main.querySelectorAll('*')].find(e => e.children.length === 0 && e.textContent.trim() === label);"
        + " for (let b = el && el.parentElement; b && b !== main; b = b.parentElement) {"
        + "   const rest = b.innerText.replace(label, ''); if (/\\d/.test(rest)) return rest; }"
        + " return null; }";

  private Locator main() {
    return page.getByRole(AriaRole.MAIN);
  }

  private static Locator.GetByRoleOptions exactName(String name) {
    return new Locator.GetByRoleOptions().setName(name).setExact(true);
  }

  private static Locator.GetByTextOptions exactText() {
    return new Locator.GetByTextOptions().setExact(true);
  }
}
