package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildTest extends BaseTest{

    @Test(groups = {"framework"}, description = "verify page title and perform login")
    public void DemoTest()  {
        String eventTitle = "Playwright automation framework event";
        // LOGIN...
        LoginPage loginpage = new LoginPage(page, baseURL);
        DashboardPage dashboardPage = loginpage.loginToApplication(); // Login and get the DashboardPage object
        dashboardPage.waitForEventsToLoad();

        // Step1: Create event from admin page
        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        adminEventsPage.createEvent(
                eventTitle,
                "Description of Playwright New Event",
                "Test City",
                "Test Venue",
                "2027-11-30T18:18",
                "40",
                "40");

        //Step 2: Find newly created event
        EventsPage eventsPage = new EventsPage(page);
        eventsPage.goTo();
        Locator targetEventCard = eventsPage.findEventCard(eventTitle);
        int seatsBeforeBooking = eventsPage.getSeatsCount(targetEventCard); //Get seat no's before booking

        // Step3: Book the event
        BookingFormPage bookingFormPage = eventsPage.proceedToBookingEvent(targetEventCard);
        bookingFormPage.fillAndConfirm("Test Studenu", "student@gmail.com", "9876543210");
    }
}

