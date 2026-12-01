package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class UIValidationContinuedTest {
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
        page.navigate("https://rahulshettyacademy.com/AutomationPractice/");
   }

    @AfterMethod
    public void teardown() {
        // Stop tracing and export it into a zip archive.
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
        browser.close();
    }

    @Test(groups = {"smoke"})
    public void popupValidation(){
        assertThat(page.getByPlaceholder("Hide/Show Example")).isVisible();
        page.locator("#hide-textbox").click();
        assertThat(page.getByPlaceholder("Hide/Show Example")).isHidden();
        page.locator("#show-textbox").click();
        assertThat(page.getByPlaceholder("Hide/Show Example")).isVisible();

        page.onDialog(dialog -> dialog.accept());
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Alert")).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Top")).click();

        // Frames
        FrameLocator framesPage = page.frameLocator("#courses-iframe");
        framesPage.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("Learning paths")).click();
        String textCheck = framesPage.locator(".inner-box h1").textContent();
        System.out.println("Text: "+textCheck);
    }

    @Test
    public void screenshotTest() {
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagescreenshot.png")).setFullPage(true));
        //component level screenshot
        Locator displayededitBox = page.getByPlaceholder("Hide/Show Example");
        displayededitBox.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("editBoxScreenshot.png")));
        // if no edit box then screenshot won't be taken it will throw error.
        page.locator("#hide-textbox").click();
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagePostScreenshot.png")).setFullPage(true));
    }

}
