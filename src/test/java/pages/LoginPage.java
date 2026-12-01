package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage{

    Page page;
    String baseURL;
    private static final String email_Label = "email";
    private static final String password_Label = "Password";

    public LoginPage(Page page, String baseURL) {
        this.page = page;
        this.baseURL = baseURL;
    }

    public DashboardPage loginToApplication() {
        page.navigate(baseURL);
        System.out.println("Page title: " + page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        // LOGIN...
        page.getByLabel(email_Label).fill("gaurighodake116@gmail.com");
        page.getByLabel(password_Label).fill("MyNewPractice26@");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        DashboardPage dashboardPage = new DashboardPage(page); // Create a new instance of DashboardPage and pass the current page
        return dashboardPage; //return the DashboardPage object to the test class


    }
}
