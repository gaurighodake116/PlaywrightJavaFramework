package tests;

import com.microsoft.playwright.Locator;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.*;
import utils.DataProviderUtil;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.util.HashMap;

public class FrameworkBuildDataDrivenTest extends BaseTest{
    @DataProvider(name = "eventBookingData")
    public Object[][] eventBookingData() throws IOException {
        return DataProviderUtil.getJsonDataToMap("/src/test/resources/eventBookingData.json");
    }

    @Test(groups = {"framework"},
            dataProvider = "eventBookingData",
            description = "verify page title and perform login")
    public void DataDrivenDemoTest(HashMap<String, String> data)  {

        // LOGIN...
        LoginPage loginpage = new LoginPage(page, baseURL);
        DashboardPage dashboardPage = loginpage.loginToApplication(); // Login and get the DashboardPage object
        dashboardPage.waitForEventsToLoad();

        // Step1: Create event from admin page
        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        adminEventsPage.createEvent(
                data.get("titlePrefix"),
                data.get("description"),
                data.get("city"),
                data.get("venue"),
                data.get("dateTime"),
                data.get("price"),
                data.get("totalSeats")
                );

        //Step 2: Find newly created event
        EventsPage eventsPage = new EventsPage(page);
        eventsPage.goTo();
        Locator targetEventCard = eventsPage.findEventCard(data.get("titlePrefix"));
        int seatsBeforeBooking = eventsPage.getSeatsCount(targetEventCard); //Get seat no's before booking

        // Step3: Book the event
        BookingFormPage bookingFormPage = eventsPage.proceedToBookingEvent(targetEventCard);
        bookingFormPage.fillAndConfirm(data.get("fullName"), data.get("email"), data.get("phone"));
    }
}
