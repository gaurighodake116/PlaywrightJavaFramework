package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

//route.fulfill() = browser calls API with request -> API sends Response -> Modify response with route.fulfiil() -> Modified response renders on front end
//route.resume() = browser calls API with request -> request is modified with route.resume() -> API sends Response -> Modified response renders on front end

public class mockWebTest {
    Browser browser;
    Page page;

    @BeforeMethod
    public void setup() {
        Playwright playwright = Playwright.create();
        browser = playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
    }

    @AfterMethod
    public void teardown() {
        browser.close();
    }

    @Test(description = "sandbox banner is shown when 6 events are returned")
    public void routeFulfillTest() {
        System.out.println("Page title: " + page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        // LOGIN...
        page.getByLabel("email").fill("gaurighodake116@gmail.com");
        page.getByLabel("Password").fill("MyNewPractice26@");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        // Verify successful login by checking homepage is visible
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →")))
                .isVisible();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Admin")).click();

        // Create event from admin page
        // --> 6 events are returned: sandbox banner is shown
        page.route("**/api/events**", route -> route.fulfill(new Route.FulfillOptions()
                .setPath(Paths.get("src/test/resources/events_6.json"))));
        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        Locator eventCards = page.getByTestId("event-card");
        assertThat(eventCards.first()).isVisible();//5sec
        System.out.println("Number of event cards displayed: " + eventCards.count());
        Assert.assertEquals(eventCards.count(), 6, "Expected 6 event cards to be displayed");
        assertThat(page.locator(".mx-1").first()).isVisible();
        System.out.println("6 events are returned: sandbox banner is shown");

        //--> less than 6 events are returned: sandbox banner is not shown
        page.route("**/api/events**", route -> route.fulfill(new Route.FulfillOptions()
                .setPath(Paths.get("src/test/resources/events_4.json"))));
        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        Locator eventCards1 = page.getByTestId("event-card");
        assertThat(eventCards1.first()).isVisible();//5sec
        System.out.println("Number of event cards displayed: " + eventCards1.count());
        Assert.assertEquals(eventCards1.count(), 4, "Expected 4 event cards to be displayed");
        assertThat(page.locator(".mx-1").first()).isHidden();
        System.out.println("less than 6 events are returned: sandbox banner is not shown");

        page.waitForTimeout(8000);
    }

    // here mocking the request with another request
    @Test(description = "mocking the request with another request")
    public void routeResumeTest() {
        // LOGIN...
        page.getByLabel("email").fill("gaurighodake116@gmail.com");
        page.getByLabel("Password").fill("MyNewPractice26@");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        // Verify successful login by checking homepage is visible
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →")))
                .isVisible();
        // click on bookings and listens to modify the request with wrong request to get access denied message
        page.getByTestId("nav-bookings").click();
        page.route("**/api/bookings**",
                route -> route.resume(new Route.ResumeOptions().setUrl("https://api.eventhub.rahulshettyacademy.com/api/bookings/72116")));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).first().click();
        assertThat(page.getByText("(?i)access denied")).isVisible();
        page.waitForTimeout(8000);
    }

    //My own practice of mocking APIs
    @Test
    public void myMockingAPITest() {
        page.getByLabel("email").fill("gaurighodake116@gmail.com");
        page.getByLabel("Password").fill("MyNewPractice26@");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        // Verify successful login by checking homepage is visible
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →")))
                .isVisible();
        // click on "Add New Event" and create a new event
        page.route("**/api/events**",
                route -> route.resume(
                        new Route.ResumeOptions()
                                .setUrl("https://eventhub.rahulshettyacademy.com/bookings/83719")
                ));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).first().click();

        page.waitForTimeout(8000);

    }
}