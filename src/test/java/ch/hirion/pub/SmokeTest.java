package ch.hirion.pub;

import ch.hirion.support.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertTrue;

/** Group PUB: home page smoke, openspec/specs/home-page/spec.md. Guest only. */
@Epic("Public site")
@Feature("home-page")
public class SmokeTest extends BaseTest {

  /** Digits with any thousands separator, then the rest of the counter line. */
  private static final Pattern OPEN_JOBS = Pattern.compile(
        "^([\\d,.'’\\s]+) open jobs? for \"Accountant\" in Switzerland right now$");
  /** The counter asks the server for every title. */
  private static final LocatorAssertions.IsVisibleOptions COUNTED =
        new LocatorAssertions.IsVisibleOptions().setTimeout(15_000);
  private static final Map<String, String> HEADER_LINKS = Map.of("How it works", "/#how", "Pricing", "/#pricing",
        "FAQ", "/#faq", "About", "/about", "Contact", "/contact", "For employers", "/for-employers",
        "Sign in", "/login", "Get started", "/signup");

  private Locator faq;
  private Locator pricing;
  private Locator jobCount;

  @BeforeMethod(alwaysRun = true) // runs after BaseTest.openContext (superclass first)
  public void openHome() {
    // "load" never fires within 10 s on the live site; assertions auto-wait for their elements anyway.
    // Page loads get their own 30 s limit (the live site is slow in bursts); element waits stay at 10 s.
    page.setDefaultNavigationTimeout(30_000);
    page.navigate("/", new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    // The page is server-rendered (TanStack Start): buttons are visible before React hydrates and
    // clicks before that are lost. TanStack deletes window.$_TSR once hydrated and the stream ended.
    page.waitForFunction("() => !('$_TSR' in window)", null,
          new Page.WaitForFunctionOptions().setTimeout(30_000));
    faq = page.locator("#faq"); // locator-exception: section anchor #faq
    pricing = page.locator("#pricing"); // locator-exception: section anchor #pricing
    jobCount = page.locator("#job-count"); // locator-exception: section anchor #job-count
  }

  private Locator inSection(Locator section, AriaRole role, String name) {
    return section.getByRole(role, new Locator.GetByRoleOptions().setName(name).setExact(true));
  }

  private Locator text(Locator section, String exact) {
    return section.getByText(exact, new Locator.GetByTextOptions().setExact(true));
  }

  // PUB-1

  @Story("PUB-1 Hero call to action opens signup")
  @Test(description = "PUB-1 Guest clicks the hero CTA")
  public void pub1_heroCtaOpensSignup() {
    heroLink("For job seekers").click();
    assertThat(page).hasURL(Pattern.compile("/signup([?#].*)?$"));
  }

  @Story("PUB-1 Hero call to action opens signup")
  @Test(description = "PUB-1 Employer clicks the hero link")
  public void pub1_heroEmployersLink() {
    heroLink("For employers").click();
    assertThat(page).hasURL(Pattern.compile("/for-employers([?#].*)?$"));
  }

  /** The closing section of the page repeats both hero links; the hero comes first in main. */
  private Locator heroLink(String name) {
    return inSection(page.getByRole(AriaRole.MAIN), AriaRole.LINK, name).first();
  }

  // PUB-2

  @Story("PUB-2 FAQ items expand as an accordion")
  @Test(description = "PUB-2 FAQ item starts collapsed")
  public void pub2_faqStartsCollapsed() {
    Locator question = inSection(faq, AriaRole.BUTTON, "Is Hirion free to use?");
    question.scrollIntoViewIfNeeded();
    assertThat(question).hasAttribute("aria-expanded", "false");
  }

  @Story("PUB-2 FAQ items expand as an accordion")
  @Test(description = "PUB-2 Clicking a FAQ item expands it")
  public void pub2_faqClickExpands() {
    Locator question = inSection(faq, AriaRole.BUTTON, "Is Hirion free to use?");
    question.click();
    assertThat(question).hasAttribute("aria-expanded", "true");
  }

  @Story("PUB-2 FAQ items expand as an accordion")
  @Test(description = "PUB-2 Expanded FAQ item shows its answer")
  public void pub2_faqShowsAnswer() {
    inSection(faq, AriaRole.BUTTON, "Is Hirion free to use?").click();
    assertThat(faq.getByText(Pattern.compile("^Get started for free and upgrade whenever you need")))
          .isVisible();
  }

  // PUB-3

  @Story("PUB-3 Pricing shows plans per billing period")
  @Test(description = "PUB-3 Pricing is visible to a guest")
  public void pub3_pricingVisibleToGuest() {
    assertThat(pricing).isVisible();
    assertThat(inSection(pricing, AriaRole.BUTTON, "Monthly")).isVisible();
    assertThat(inSection(pricing, AriaRole.BUTTON, "Yearly")).isVisible();
    for (String plan : List.of("Free", "Basic", "Premium")) {
      assertThat(text(pricing, plan)).isVisible();
    }
  }

  @Story("PUB-3 Pricing shows plans per billing period")
  @Test(description = "PUB-3 Yearly is the default period")
  public void pub3_yearlyIsDefault() {
    pricing.scrollIntoViewIfNeeded();
    assertYearlyPrices();
    assertThat(text(pricing, "CHF 0")).isVisible();
  }

  @Story("PUB-3 Pricing shows plans per billing period")
  @Test(description = "PUB-3 Monthly price")
  public void pub3_monthlyPrice() {
    inSection(pricing, AriaRole.BUTTON, "Monthly").click();
    assertThat(text(pricing, "CHF 3")).isVisible();
    assertThat(text(pricing, "CHF 15")).isVisible();
    assertThat(text(pricing, "/month")).hasCount(2); // Basic and Premium
    assertThat(text(pricing, "CHF 120")).isHidden();
  }

  @Story("PUB-3 Pricing shows plans per billing period")
  @Test(description = "PUB-3 Switching back to Yearly")
  public void pub3_backToYearly() {
    inSection(pricing, AriaRole.BUTTON, "Monthly").click();
    assertThat(text(pricing, "CHF 15")).isVisible(); // the switch happened before going back
    inSection(pricing, AriaRole.BUTTON, "Yearly").click();
    assertYearlyPrices();
  }

  /** Yearly: Basic "CHF 10" and Premium "CHF 120", each with "/year" (exact texts, one element each). */
  private void assertYearlyPrices() {
    assertThat(text(pricing, "CHF 10")).isVisible();
    assertThat(text(pricing, "CHF 120")).isVisible();
    assertThat(text(pricing, "/year")).hasCount(2); // Basic and Premium
    assertThat(text(pricing, "/year").first()).isVisible();
  }

  // PUB-4

  @Story("PUB-4 Pricing period toggle exposes its state")
  @Test(description = "PUB-4 Selected period is aria-pressed")
  public void pub4_selectedPeriodIsAriaPressed() {
    inSection(pricing, AriaRole.BUTTON, "Monthly").click();
    assertThat(inSection(pricing, AriaRole.BUTTON, "Monthly")).hasAttribute("aria-pressed", "true");
    assertThat(inSection(pricing, AriaRole.BUTTON, "Yearly")).hasAttribute("aria-pressed", "false");
  }

  // PUB-5: stop at the /signup URL, never continue the signup

  @Story("PUB-5 Plan cards link to signup")
  @Test(description = "PUB-5 Free plan CTA")
  public void pub5_freePlanCta() {
    inSection(pricing, AriaRole.LINK, "Start free").click();
    assertThat(page).hasURL(Pattern.compile("/signup\\?(.*&)?plan=free(&.*)?$"));
  }

  @Story("PUB-5 Plan cards link to signup")
  @Test(description = "PUB-5 Basic plan CTA")
  public void pub5_basicPlanCta() {
    // followed since D16 was fixed (2026-10-25): signup keeps plan=basic in the URL
    inSection(pricing, AriaRole.LINK, "Choose Basic").click();
    assertThat(page).hasURL(Pattern.compile("/signup\\?(.*&)?plan=basic(&.*)?$"));
  }

  @Story("PUB-5 Plan cards link to signup")
  @Test(description = "PUB-5 Paid plan CTA")
  public void pub5_paidPlanCta() {
    inSection(pricing, AriaRole.LINK, "Start 7-day free trial").click();
    assertThat(page).hasURL(Pattern.compile("/signup\\?(.*&)?plan=trial(&.*)?$"));
  }

  // PUB-6: read-only searches; the numbers change daily, so only "> 0" is checked

  /**
   * Waits for the counter's answer. The site sometimes has no job data for some seconds and says so (candidate D27,
   * 3 of 12 CI runs by 2026-12-30): the test still fails, without a retry, but it names the reason.
   */
  private void assertCounted(Locator answer) {
    Locator noData = jobCount.getByText("Could not count right now", new Locator.GetByTextOptions().setExact(false));
    assertThat(answer.or(noData)).isVisible(COUNTED);
    assertTrue(noData.count() == 0, "candidate defect D27, the site has no job data at the moment. The job counter says: "
          + (noData.count() == 0 ? "" : noData.innerText()));
    assertThat(answer).isVisible();
  }

  @Story("PUB-6 Live job counter")
  @Test(description = "PUB-6 Suggested title shows a count")
  public void pub6_suggestedTitleShowsCount() {
    inSection(jobCount, AriaRole.BUTTON, "Accountant").click();
    Locator line = jobCount.getByText(OPEN_JOBS);
    assertCounted(line);
    Matcher found = OPEN_JOBS.matcher(line.innerText().trim());
    assertTrue(found.matches(), "counter line: " + line.innerText());
    assertTrue(Integer.parseInt(found.group(1).replaceAll("\\D", "")) > 0, "no open jobs: " + line.innerText());
    assertThat(jobCount.getByText(Pattern.compile("^Top cantons$", Pattern.CASE_INSENSITIVE))).isVisible();
    assertThat(inSection(jobCount, AriaRole.LINK, "Get the ones that fit your CV")).hasAttribute("href", "/signup");
  }

  @Story("PUB-6 Live job counter")
  @Test(description = "PUB-6 Unknown title shows no jobs")
  public void pub6_unknownTitleShowsNoJobs() {
    jobCount.getByRole(AriaRole.TEXTBOX, new Locator.GetByRoleOptions().setName("e.g. Financial Controller")
          .setExact(true)).fill("zzqxwv");
    inSection(jobCount, AriaRole.BUTTON, "Show results").click();
    assertCounted(jobCount.getByText(Pattern.compile("^No jobs titled \"zzqxwv\" right now\\.")));
  }

  @Story("PUB-6 Live job counter")
  @Test(description = "PUB-6 Empty title cannot be searched")
  public void pub6_emptyTitleDisabled() {
    assertThat(inSection(jobCount, AriaRole.BUTTON, "Show results")).isDisabled();
  }

  // PUB-7

  @Story("PUB-7 Header links")
  @Test(description = "PUB-7 Header link targets")
  public void pub7_headerLinkTargets() {
    page.setViewportSize(1280, 800); // the links are hidden on phones
    Locator header = page.getByRole(AriaRole.BANNER);
    HEADER_LINKS.forEach((name, href) ->
          assertThat(inSection(header, AriaRole.LINK, name)).hasAttribute("href", href));
  }
}
