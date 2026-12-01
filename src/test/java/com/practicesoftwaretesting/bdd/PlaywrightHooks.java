package com.practicesoftwaretesting.bdd;

import com.practicesoftwaretesting.config.PlaywrightConfig;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.qameta.allure.Allure;

/**
 * Opens and closes the browser context around every scenario.
 * Order: @Before runs low -> high, @After runs high -> low, so this wraps all other hooks.
 */
public class PlaywrightHooks {

    private final ScenarioContext ctx;

    public PlaywrightHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 0)
    public void openBrowserContext() {
        var browser = PlaywrightConfig.browserName();
        Allure.parameter("browser", browser);
        // The same scenario run on another browser is a different result, not a retry
        Allure.getLifecycle().updateTest(result -> result.setHistoryId(result.getHistoryId() + "-" + browser));
        ctx.open();
    }

    @After(order = 0)
    public void closeBrowserContext() {
        ctx.close();
    }

    @AfterAll
    public static void closeBrowsers() {
        ScenarioContext.closeAll();
    }
}
