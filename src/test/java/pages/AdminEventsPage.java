package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {
    Page page;
    private static final String EVENT_TITLE_INPUT = "#event-title-input";
    private static final String DESCRIPTION_TEXTAREA = "#admin-event-form textarea";
    private static final String CATEGORY_LABEL = "Category";
    private static final String CITY_LABEL = "City";
    private static final String VENUE_LABEL = "Venue";
    private static final String DATE_TIME_INPUT = "//input[@id='event-date-&-time']";
    private static final String PRICE_LABEL = "Price ($)";
    private static final String TOTAL_SEATS_INPUT = "#total-seats";
    private static final String ADD_EVENT_BUTTON = "#add-event-btn";
    private static final String SUCCESS_TOAST_MESSAGE = "Event created!";



    public AdminEventsPage(Page page) {
    this.page = page;
    }

    public void goTo(){
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
    }

    public void createEvent(String title, String description, String city, String venue, String dateTime, String price, String totalSeats) {
        // Step1: Create event from admin page
        page.locator(EVENT_TITLE_INPUT).fill(title);
        page.locator(DESCRIPTION_TEXTAREA).fill(description);
        page.getByLabel(CITY_LABEL ).fill(city);
        page.getByLabel(VENUE_LABEL).fill(venue);
        page.locator(DATE_TIME_INPUT).fill(dateTime);
        page.getByLabel(PRICE_LABEL).fill(price);
        page.locator(TOTAL_SEATS_INPUT).fill(totalSeats);
        page.locator(ADD_EVENT_BUTTON).click();
        assertThat(page.getByText(SUCCESS_TOAST_MESSAGE)).isVisible();
    }



    public void bookEvent(Locator targeEvent){
        // Step3: Book the event
        Locator targetEvent = null;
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
    }

}
