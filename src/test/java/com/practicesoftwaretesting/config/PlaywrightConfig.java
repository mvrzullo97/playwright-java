package com.practicesoftwaretesting.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/**
 * Single source of run configuration. Values come from system properties set by failsafe
 * (see pom.xml) and can be overridden on the command line: -Dbrowser=firefox -Dheadless=false
 */
public final class PlaywrightConfig {

    public static final String BASE_URL = "https://practicesoftwaretesting.com";
    public static final String API_URL = "https://api.practicesoftwaretesting.com";
    public static final String TEST_ID_ATTRIBUTE = "data-test";

    private PlaywrightConfig() {
    }

    public static String browserName() {
        return System.getProperty("browser", "chromium");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    public static Browser launch(Playwright playwright) {
        var type = switch (browserName()) {
            case "chromium" -> playwright.chromium();
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> throw new IllegalArgumentException("Unknown browser: " + browserName());
        };
        return type.launch(new BrowserType.LaunchOptions().setHeadless(headless()));
    }

    public static Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions()
                .setBaseURL(BASE_URL)
                .setViewportSize(1440, 900);
    }
}
