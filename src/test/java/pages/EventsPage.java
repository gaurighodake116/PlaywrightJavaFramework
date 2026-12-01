package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.LoadState;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventsPage {
    Page page;
    private static final String CREATED_EVENT = "#nav-events";
    private static final String EVENT_CARD = "[data-testid='event-card']";
    private static final String BookingEventButton = "book-now-btn";

    public EventsPage(Page page){
        this.page = page;

    }

    public void goTo(){
        page.locator(CREATED_EVENT).click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED); //Check whether navigation is successful
        System.out.println("Current URL: " + page.url());
    }

    public Locator waitForEventsToLoad(){
        page.waitForSelector(EVENT_CARD);
        Locator eventCards = page.locator(EVENT_CARD);
        assertThat(eventCards.first()).isVisible();// Wait for the cards to appear
        //System.out.println("Total event cards: " + eventCards.count());
        return eventCards; // return eventCards locator
    }

    public Locator findEventCard(String titleCard){
        Locator eventCards = waitForEventsToLoad(); // catch eventCards locator
        Locator targetEventCard = eventCards.filter(new Locator.FilterOptions().setHasText(titleCard));
        assertThat(targetEventCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); // Wait up to 10 seconds for the event to be visible
        return targetEventCard;
    }

    public int getSeatsCount(Locator targetEventCard){
        String seatsText = targetEventCard.getByText("seats").innerText(); //Get the seats text before booking
        System.out.println("Seats text: " + seatsText);
        int seatsBeforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
        System.out.println("Seats Number Before Booking: " + seatsBeforeBooking);
        return seatsBeforeBooking;
    }

    public BookingFormPage proceedToBookingEvent(Locator targetEventCard){
        targetEventCard.getByTestId(BookingEventButton).click();
        return new BookingFormPage(page);
    }

}
