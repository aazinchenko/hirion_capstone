package ch.hirion.journey;

import ch.hirion.support.AuthenticatedTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Group DASH: /dashboard of the registered test user, openspec/changes/update-signed-in-tests-to-new-site/specs/dashboard.
 *
 * <p>Starts signed in from .auth/user.json (written by reg9) and is skipped when group "registered" did not
 * pass. The sidebar "Account menu" opens every section. A Free user sees no jobs: the Job Feed shows two cards
 * (DASH-13), Saved, Applied, Archive and Analytics show the plan gate (DASH-7, DASH-14).
 * Never clicked: "View plans" and the gate link "Start free trial" / "Upgrade to Premium" (buy=premium leads to the
 * checkout). "Save preferences" is clicked only in dash12. Emails and passwords are never printed.
 */
@Epic("User journey")
@Feature("dashboard")
public class DashboardTest extends AuthenticatedTest {

  private static final Pattern DASHBOARD_URL = Pattern.compile("/dashboard([?#].*)?$");
  private static final String FEED_HEADING = "Your job matches";
  private static final Map<String, String> SIDEBAR_LINKS = Map.ofEntries(
        Map.entry("Job Feed", "/dashboard?tab=feed"), Map.entry("Saved", "/dashboard?tab=saved"),
        Map.entry("Applied", "/dashboard?tab=applied"), Map.entry("Archive", "/dashboard?tab=archive"),
        Map.entry("Introductions", "/introductions"), Map.entry("Messages", "/messages"),
        Map.entry("Analytics", "/dashboard?tab=analytics"), Map.entry("My CVs", "/documents/cvs"),
        Map.entry("Cover Letters", "/documents/letters"), Map.entry("Profile", "/settings?section=profile"),
        Map.entry("Refer & Earn", "/refer"), Map.entry("Preferences", "/dashboard?tab=preferences"),
        Map.entry("Security", "/settings?section=security"), Map.entry("Plan & Billing", "/settings?section=plan"));
  /** Job actions of a paid plan: a Free user's Job Feed has none of them. */
  private static final List<String> JOB_ACTIONS = List.of("View job", "Save", "Hide");
  private static final List<String> PREFERENCE_FIELDS = List.of("Roles", "Work mode", "Employment type", "Locations",
        "Industries", "Company type", "Employment eligibility", "Where are you currently based?", "When you can start",
        "Seniority", "Languages");
  /** N depends on what the CV analysis finds. */
  private static final Pattern PROFILE_STEPS_HEADING = Pattern.compile("^Your profile: \\d+ of 7 done$");
  private static final List<String> PROFILE_STEPS = List.of("CV", "Target roles", "Regions", "Languages",
        "Work permit", "Where you're based", "Start date");
  private static final String GATE_TEXT = "This feature is not available for free plans.";
  /** The text depends on whether the account can still have a trial; an emoji may stand before it. */
  private static final Pattern GATE_LINK = Pattern.compile("(Start free trial|Upgrade to Premium)$");
  private static final LocatorAssertions.IsVisibleOptions SLOW =
        new LocatorAssertions.IsVisibleOptions().setTimeout(15_000);
  // ---------------------------------------------------------------------------------------------
  // DASH-1

  @Story("DASH-1 Dashboard heading and sidebar")
  @Test(priority = 1, dependsOnGroups = "registered", description = "DASH-1 Dashboard is rendered")
  public void dash1_dashboardRendered() {
    openDashboard();
    SIDEBAR_LINKS.forEach((name, href) -> assertThat(sidebarLink(name)).hasAttribute("href", href));
  }

  // DASH-13

  @Story("DASH-13 Free dashboard shows the Talent Pool and the market scan")
  @Test(priority = 2, dependsOnGroups = "registered", description = "DASH-13 Free dashboard cards")
  public void dash13_freeDashboardCards() {
    openDashboard();
    assertThat(role(AriaRole.HEADING, "You're part of the Hirion Talent Pool")).isVisible(SLOW);
    assertThat(role(AriaRole.HEADING, "Let Hirion scan the job market for you")).isVisible();
    assertThat(main().getByText("Active", exactOptions())).isVisible();
    assertThat(main().getByText("Available with paid plans", exactOptions())).isVisible();
    assertThat(main().getByRole(AriaRole.LINK, exactName("View plans"))).hasAttribute("href", "/settings?section=plan");
    for (String name : JOB_ACTIONS) {
      assertThat(main().getByRole(AriaRole.BUTTON, exactName(name))).hasCount(0);
    }
  }

  // DASH-15 ("Complete my profile" only opens Preferences)

  @Story("DASH-15 Profile progress")
  @Test(priority = 3, dependsOnGroups = "registered", description = "DASH-15 Complete my profile opens Preferences")
  public void dash15_completeMyProfileOpensPreferences() {
    openDashboard();
    assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(PROFILE_STEPS_HEADING)))
          .isVisible(SLOW);
    for (String step : PROFILE_STEPS) {
      assertThat(main().getByRole(AriaRole.LISTITEM).getByText(step, exactOptions())).isVisible();
    }
    role(AriaRole.BUTTON, "Complete my profile").click();
    assertThat(h1("Preferences")).isVisible(SLOW);
  }

  // DASH-14 and DASH-7 (the gate link is checked, never clicked)

  @Story("DASH-14 Saved, Applied and Archive are locked for a Free user")
  @Test(priority = 4, dependsOnGroups = "registered", description = "DASH-14 Plan gate on Saved, Applied and Archive")
  public void dash14_listsAreLockedForFree() {
    openDashboard();
    for (String name : List.of("Saved", "Applied", "Archive")) {
      openSection(name);
      assertPlanGate();
    }
  }

  @Story("DASH-7 Analytics is Pro-only for a Free user")
  @Test(priority = 10, dependsOnGroups = "registered", description = "DASH-7 Free user sees the Pro gate on Analytics")
  public void dash7_analyticsProGate() {
    openDashboard();
    openSection("Analytics");
    assertPlanGate();
  }

  // DASH-9

  @Story("DASH-9 Preferences form")
  @Test(priority = 11, dependsOnGroups = "registered", description = "DASH-9 Preferences is rendered")
  public void dash9_preferencesRendered() {
    openDashboard();
    openSection("Preferences");
    // Each field is a section with an h3 heading.
    for (String name : PREFERENCE_FIELDS) {
      assertThat(role(AriaRole.HEADING, name)).isVisible();
    }
    assertThat(role(AriaRole.BUTTON, "Save preferences")).isVisible(); // presence only, clicked in dash12
  }

  // DASH-12 (the only test that clicks "Save preferences")

  @Story("DASH-12 Preferences are saved")
  @Test(priority = 12, dependsOnGroups = "registered", description = "DASH-12 Work mode survives a reload")
  public void dash12_workModeSurvivesReload() {
    openDashboard();
    openSection("Preferences");
    assertThat(role(AriaRole.BUTTON, "Save preferences")).isVisible();
    // Precondition: if "Remote" were already chosen, clicking the option could remove it again.
    Assert.assertEquals(page.getByRole(AriaRole.MAIN).getByText("Remote", exactOptions()).count(), 0,
          "\"Remote\" is already selected before the test");

    role(AriaRole.COMBOBOX, "Work mode: Add work mode").click(); // the name ends with the current choice
    role(AriaRole.OPTION, "Remote").click();
    page.keyboard().press("Escape"); // close the picker, the chip stays
    assertThat(page.getByRole(AriaRole.MAIN).getByText("Remote", exactOptions())).isVisible();

    role(AriaRole.BUTTON, "Save preferences").click();
    assertThat(notifications().getByText("Preferences saved", exactOptions())).isVisible(SLOW);

    reload();
    openSection("Preferences");
    assertThat(page.getByRole(AriaRole.MAIN).getByText("Remote", exactOptions())).isVisible(SLOW);
  }

  // ---------------------------------------------------------------------------------------------
  // Helpers. None of them clicks "View plans", the gate link or "Save preferences".

  private void openDashboard() {
    open("/dashboard");
    assertThat(page).hasURL(DASHBOARD_URL);
    assertThat(h1(FEED_HEADING)).isVisible(SLOW);
  }

  /** The aria-label is the name alone, so the counters ("Saved 0") are not part of it. */
  private Locator sidebarLink(String name) {
    return page.getByRole(AriaRole.NAVIGATION, new Page.GetByRoleOptions().setName("Account menu").setExact(true))
          .getByRole(AriaRole.LINK, exactName(name));
  }

  private void openSection(String name) {
    sidebarLink(name).click();
    assertThat(h1(name)).isVisible(SLOW);
  }

  /** The gate link appears only after the server said whether the account can have a trial. */
  private void assertPlanGate() {
    assertThat(main().getByText(GATE_TEXT, exactOptions())).isVisible(SLOW);
    assertThat(main().getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(GATE_LINK)))
          .hasAttribute("href", "/settings?section=plan&buy=premium",
                new LocatorAssertions.HasAttributeOptions().setTimeout(15_000));
  }

  private Locator notifications() {
    return page.getByRole(AriaRole.REGION,
          new Page.GetByRoleOptions().setName(Pattern.compile("^Notifications")));
  }

  private Locator main() {
    return page.getByRole(AriaRole.MAIN);
  }

  private static Locator.GetByRoleOptions exactName(String name) {
    return new Locator.GetByRoleOptions().setName(name).setExact(true);
  }

  private static Locator.GetByTextOptions exactOptions() {
    return new Locator.GetByTextOptions().setExact(true);
  }
}
