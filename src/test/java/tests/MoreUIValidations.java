package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

public class MoreUIValidations {
    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        // newContext() creates a new incognito browser context, which is isolated from other contexts and does not share cookies or cache.
        context = browser.newContext();

        // Start tracing before creating / navigating a page.
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        page = context.newPage();
        page.navigate("https://rahulshettyacademy.com/loginpagePractise/");
    }

    @AfterMethod
    public void teardown() {
        // Stop tracing and export it into a zip archive.
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
        browser.close();
    }

    @Test
    public void ChildWindowHandle() {
        Locator blinkingText = page.locator(".blinkingText");
        System.out.println("Blinking Text: " + blinkingText.first().textContent());
        Page newPage = context.waitForPage(() -> blinkingText.first().click());
        newPage.waitForLoadState();
        System.out.println("New Page Title: " + newPage.title());
        String childText = newPage.locator(".red").textContent();
        String emailId = childText.split("at ")[1].split(" ")[0];
        System.out.println("Email ID from Child Window Text: " + emailId);

        page.getByLabel("Username").fill(emailId);
        page.waitForTimeout(4000);
    }

    @Test(groups = {"smoke"})
    public void UIControls() {
        Locator UserRdBTn = page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("User"));
        UserRdBTn.click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
        Assert.assertTrue(UserRdBTn.isChecked());
        page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");
        Locator checkBoxTerm = page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("I agree to the terms and conditions"));
        checkBoxTerm.check();
        Assert.assertTrue(checkBoxTerm.isChecked());
        page.waitForTimeout(4000);
    }
}

