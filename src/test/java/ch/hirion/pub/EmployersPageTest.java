package ch.hirion.pub;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * Group EMP: public page /for-employers, openspec/changes/update-public-tests-to-new-site/specs/employers-page.
 * NEVER a real demo request: every non-GET request is answered locally before it leaves the browser.
 * The form posts to the endpoint of the contact form, so the mock works like the one in ContactFormTest.
 */
@Epic("Public site")
@Feature("employers-page")
public class EmployersPageTest extends PublicPageTest {

  private static final String EMAIL = "qa-demo@example.com";
  private static final String FORM_API = "/api/public/contact";
  private final List<String> formRequests = new CopyOnWriteArrayList<>();

  @BeforeMethod(alwaysRun = true) // runs after BaseTest.openContext (superclass first)
  public void mockNetworkAndOpenPage() {
    formRequests.clear();
    page.route("**/*", route -> {
      Request request = route.request();
      if ("GET".equals(request.method())) {
        route.resume();
        return;
      }
      if (isFormRequest(request)) {
        formRequests.add(request.method() + " " + request.url() + " " + request.postData());
      }
      route.fulfill(new Route.FulfillOptions().setStatus(200).setContentType("application/json")
            .setBody("{\"ok\":true}"));
    });
    open("/for-employers");
  }

  private static boolean isFormRequest(Request request) {
    return !"GET".equals(request.method()) && request.url().contains(FORM_API);
  }

  private Locator requestDemo() {
    return role(AriaRole.BUTTON, "Request a demo");
  }

  private void fillForm(String email) {
    field("Name").fill("QA Demo");
    field("Company").fill("QA Test, not a real company");
    field("Work email").fill(email);
  }

  /** Waits 2 s for a request to the form endpoint and fails if one shows up; then checks the count. */
  private void assertNoMoreFormRequests(int expectedRecorded) {
    try {
      page.waitForRequest(EmployersPageTest::isFormRequest,
            new Page.WaitForRequestOptions().setTimeout(2000), () -> { });
      fail("unexpected request to " + FORM_API + ", recorded: " + formRequests);
    } catch (TimeoutError expected) {
      // no further form request within 2 s
    }
    assertEquals(formRequests.size(), expectedRecorded, "requests to " + FORM_API + ": " + formRequests);
  }

  // EMP-1

  @Story("EMP-1 Employers page")
  @Test(description = "EMP-1 Employers page is rendered")
  public void emp1_pageRendered() {
    assertThat(page).hasTitle("For employers · Hirion");
    assertThat(h1("Stop searching the old way. Hiring is changing.")).isVisible();
    for (String label : List.of("Name", "Company", "Work email")) {
      assertThat(field(label)).hasAttribute("required", Pattern.compile(".*"));
    }
    assertThat(requestDemo()).isVisible();
  }

  // EMP-2

  @Story("EMP-2 Invalid demo request is not sent")
  @Test(description = "EMP-2 Empty demo form is blocked")
  public void emp2_emptyFormBlocked() {
    requestDemo().click();
    assertTrue((Boolean) field("Name").evaluate("el => el.validity.valueMissing"),
          "Name should report validity.valueMissing");
    assertNoMoreFormRequests(0);
  }

  @Story("EMP-2 Invalid demo request is not sent")
  @Test(description = "EMP-2 Invalid work email is blocked")
  public void emp2_invalidEmailBlocked() {
    fillForm("not-an-email");
    requestDemo().click();
    assertTrue((Boolean) field("Work email").evaluate("el => el.validity.typeMismatch"),
          "Work email should report validity.typeMismatch");
    assertNoMoreFormRequests(0);
  }

  // EMP-3

  @Story("EMP-3 Valid demo request is sent once")
  @Test(description = "EMP-3 Valid demo request with a mocked network")
  public void emp3_validSubmitMocked() {
    fillForm(EMAIL);
    Request request = page.waitForRequest(EmployersPageTest::isFormRequest, () -> requestDemo().click());
    assertEquals(request.method(), "POST");
    String body = request.postData();
    assertTrue(body != null && body.contains(EMAIL) && body.contains("\"kind\":\"employer-demo\""),
          "request body should contain the email and the kind employer-demo: " + body);
    assertThat(page.getByText("Thank you! We'll be in touch soon.", new Page.GetByTextOptions().setExact(true)))
          .isVisible();
    assertNoMoreFormRequests(1);
  }
}
