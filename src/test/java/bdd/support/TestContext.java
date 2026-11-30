package bdd.support;

import com.microsoft.playwright.*;

/**
 * Shared state for one scenario, injected by PicoContainer into hooks and step classes.
 * Playwright and the browser are started once for the whole run; each scenario gets
 * its own isolated BrowserContext and Page.
 */
public class TestContext {

    private static Playwright playwright;
    private static Browser browser;

    private BrowserContext context;
    private Page page;

    static void launchBrowser() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch();
    }

    static void closeBrowser() {
        if (playwright != null) {
            playwright.close();
        }
    }

    void openPage() {
        context = browser.newContext();
        page = context.newPage();
    }

    void closePage() {
        if (context != null) {
            context.close();
        }
    }

    public Page page() {
        return page;
    }

    public APIRequestContext newApiContext() {
        return playwright.request().newContext();
    }
}
