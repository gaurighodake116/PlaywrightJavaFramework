package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicsTest {
    //            Browser browser = playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(false));
    //            Browser browser = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(false));
    // Run on local chrome  browser
    //            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(false));
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
        PlaywrightAssertions.setDefaultAssertionTimeout(7000); //Global timeout 7 sec for all assertions
    }

    @AfterMethod
    public void teardown() {
        browser.close();
    }

    @Test(description = "verify page title and perform login")
    public void DemoTest() {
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

        // Step1: Create event from admin page
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
        page.locator("#event-title-input").fill("My New Event");
        //page.getByPlaceholder("Describe the event…").fill("Description of My New Event");
        page.locator("#admin-event-form textarea").fill("Description of My New Event");
        page.getByLabel("Category").selectOption("Sports");
        page.getByLabel("City").fill("Test City");
        page.getByLabel("Venue").fill("Test Venue");
        page.locator("//input[@id='event-date-&-time']").fill("2027-11-30T18:18");
        page.getByLabel("Price ($)").fill("40");
        page.locator("#total-seats").fill("40");
        page.locator("#add-event-btn").click();
        assertThat(page.getByText("Event created!")).isVisible();

        //Step 2: Find newly created event
        page.locator("#nav-events").click();
        // check whether navigation is successful
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        System.out.println("Current URL: " + page.url());
//        page.waitForSelector("[data-testid='event-card']");
//        Locator events = page.locator("[data-testid='event-card']");
        Locator events = page.getByTestId("event-card");
        // Wait for the cards to appear
        events.first().waitFor();
        System.out.println("Total event cards: " + events.count());
        Locator targetEvent = events.filter(new Locator.FilterOptions().setHasText("My New Event"));
        assertThat(targetEvent).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); // Wait up to 10 seconds for the event to be visible
        // Get the seats text before booking
        String seatsText = targetEvent.getByText("seats").innerText();
        System.out.println("Seats text: " + seatsText);

        // Step3: Book the event
        targetEvent.getByTestId("book-now-btn").click();
        // check whether navigation is successful
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        System.out.println("Current URL: " + page.url());
        page.getByLabel("Full Name").fill("Test Student");
        page.locator("#customer-email").fill("student@gmail.com");
        page.getByPlaceholder("+91 98765 43210").fill("9876543210");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Confirm Booking")).click();
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
        String bookingRef = page.locator(".booking-ref").innerText();
        System.out.println("Booking Reference: " + bookingRef);
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("View My Bookings")).click();

        // Step4: Verify booking in My Bookings page
        Locator bookingCards = page.locator("#booking-card");
        Locator targetBookingCard = bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCard).isVisible();

        // -- Repeat Step 2: Find newly created event and get the seats text after booking
        page.locator("#nav-events").click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        System.out.println("Current URL: " + page.url());
        page.waitForTimeout(1000);
        Locator eventsAfterBooking = page.getByTestId("event-card");
        eventsAfterBooking.first().waitFor(); // Wait for the cards to appear
        System.out.println("Total event cards: " + eventsAfterBooking.count());
        Locator targetEventAfterBooking = events.filter(new Locator.FilterOptions().setHasText("My New Event"));
        assertThat(targetEventAfterBooking).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); // Wait up to 10 seconds for the event to be visible
        String seatsTextAfterBooking = targetEvent.getByText("seats").innerText();
        System.out.println("Seats text: " + seatsTextAfterBooking);

        // Step5: AfterBooking < BeforeBooking
        int seatsAfterBooking = Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
        int seatsBeforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
        System.out.println("Seats Number After Booking: " + seatsAfterBooking);
        System.out.println("Seats Number Before Booking: " + seatsBeforeBooking);
        Assert.assertTrue(seatsAfterBooking < seatsBeforeBooking, "Seats after booking should be less than before booking");

        page.waitForTimeout(4000);
    }
}

