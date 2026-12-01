package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingFormPage {
    Page page;
    private static final String FullNameLabel = "Full Name";
    private static final String emailID = "#customer-email";
    private static final String phoneNoPlaceholder = "+91 98765 43210";


    public BookingFormPage(Page page){
        this.page = page;

    }

    public void fillAndConfirm(String fullName, String email, String phone){
        // check whether navigation is successful
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        System.out.println("Current URL: " + page.url());
        page.getByLabel(FullNameLabel).fill(fullName);
        page.locator(emailID).fill(email);
        page.getByPlaceholder(phoneNoPlaceholder).fill(phone);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Confirm Booking")).click();
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
    }
}
