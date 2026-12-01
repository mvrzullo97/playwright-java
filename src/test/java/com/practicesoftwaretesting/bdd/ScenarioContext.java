package com.practicesoftwaretesting.bdd;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.practicesoftwaretesting.config.PlaywrightConfig;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-scenario Playwright state, injected by PicoContainer into hooks and steps.
 * Playwright objects are not thread-safe, so each worker thread of the parallel run owns
 * one Playwright + Browser; each scenario gets its own isolated BrowserContext and Page.
 */
public class ScenarioContext {

    private static final Set<Playwright> STARTED = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<Playwright> PLAYWRIGHT = ThreadLocal.withInitial(ScenarioContext::startPlaywright);
    private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(() -> PlaywrightConfig.launch(PLAYWRIGHT.get()));

    private BrowserContext context;
    private Page page;
    private APIRequestContext api;

    private static Playwright startPlaywright() {
        var playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute(PlaywrightConfig.TEST_ID_ATTRIBUTE);
        STARTED.add(playwright);
        return playwright;
    }

    static void closeAll() {
        STARTED.forEach(Playwright::close);
        STARTED.clear();
    }

    void open() {
        context = BROWSER.get().newContext(PlaywrightConfig.contextOptions());
        page = context.newPage();
    }

    void close() {
        if (api != null) {
            api.dispose();
        }
        if (context != null) {
            context.close();
        }
    }

    public Page page() {
        return page;
    }

    public BrowserContext browserContext() {
        return context;
    }

    public APIRequestContext api() {
        if (api == null) {
            api = PLAYWRIGHT.get().request().newContext(
                    new APIRequest.NewContextOptions().setBaseURL(PlaywrightConfig.API_URL));
        }
        return api;
    }
}
