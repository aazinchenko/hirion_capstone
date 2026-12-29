package ch.hirion.pub;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Group ABOUT: public page /about, openspec/changes/update-public-tests-to-new-site/specs/about-page. */
@Epic("Public site")
@Feature("about-page")
public class AboutPageTest extends PublicPageTest {

  // ABOUT-1

  @Story("ABOUT-1 About page")
  @Test(description = "ABOUT-1 About page is rendered")
  public void about1_pageRendered() {
    open("/about");
    assertThat(page).hasTitle("About Hirion, your personal AI career agent");
    assertThat(h1("Built in Switzerland. Made for the world.")).isVisible();
    Locator getStarted = page.getByRole(AriaRole.MAIN)
          .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Get started").setExact(true));
    assertThat(getStarted.first()).hasAttribute("href", "/signup"); // the page repeats the link at its end
  }
}
