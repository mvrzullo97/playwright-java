# Lifecycle & cross-cutting behaviour

`@UsePlaywright` manages the Playwright, Browser, BrowserContext and Page lifecycle. There is no base test class. Opt-in behaviour lives in **interfaces with default JUnit lifecycle methods**, and each test class composes only what it needs.

## Configuration: `OptionsFactory`

```java
package com.practicesoftwaretesting.config;

public class PlaywrightConfig implements OptionsFactory {

    public static final String BASE_URL = "https://practicesoftwaretesting.com";
    public static final String API_URL = "https://api.practicesoftwaretesting.com";

    @Override
    public Options getOptions() {
        return new Options()
                .setBaseUrl(BASE_URL)
                .setTestIdAttribute("data-test")
                .setBrowserName(System.getProperty("browser", "chromium"))
                .setHeadless(Boolean.parseBoolean(System.getProperty("headless", "true")))
                .setContextOptions(new Browser.NewContextOptions().setViewportSize(1440, 900))
                .setApiRequestOptions(new APIRequest.NewContextOptions().setBaseURL(API_URL));
        // Trace stays OFF here: WithTracing owns tracing so it can attach the zip to Allure.
    }
}
```

## Shared attachment helpers (used by JUnit interfaces *and* Cucumber hooks)

```java
package com.practicesoftwaretesting.support;

public final class AllureAttachments {
    private AllureAttachments() {}

    public static void screenshot(Page page, String name) {
        var png = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
    }

    public static void trace(Path zip) {
        try (var in = Files.newInputStream(zip)) {
            Allure.addAttachment("Playwright trace", "application/zip", in, ".zip");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
```

## `TakesFinalScreenshot`

```java
public interface TakesFinalScreenshot {
    @AfterEach
    default void takeFinalScreenshot(Page page) {
        AllureAttachments.screenshot(page, "Final screenshot");
    }
}
```

## `WithTracing`

```java
public interface WithTracing {
    @BeforeEach
    default void startTracing(BrowserContext context) {
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(true).setSources(true));
    }

    @AfterEach
    default void stopTracing(BrowserContext context, TestInfo info) {
        var zip = Path.of("target", "traces", info.getDisplayName().replaceAll("\\W+", "_") + ".zip");
        context.tracing().stop(new Tracing.StopOptions().setPath(zip));
        AllureAttachments.trace(zip);
    }
}
```

Open a trace with `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="show-trace target/traces/<name>.zip"` or at https://trace.playwright.dev.

## Composing them

```java
@UsePlaywright(PlaywrightConfig.class)
class LoginIT implements TakesFinalScreenshot, WithTracing {

    @Test
    void registeredCustomerCanLogIn(Page page, APIRequestContext api) {
        var customer = new UserApi(api).registerRandomCustomer();
        new AuthWorkflow(page).loginAs(customer);
        assertThat(new NavBar(page).userMenu()).hasText(customer.fullName());
    }
}
```

## Rules

- Parameters (`Page`, `BrowserContext`, `APIRequestContext`) are resolved by `@UsePlaywright` in test methods **and** in `@BeforeEach`/`@AfterEach`. They are the same instances within one test.
- The extension closes the context *after* all `@AfterEach` methods, so screenshots and traces are still possible there.
- A new cross-cutting concern means a new small interface (e.g. `CapturesConsoleErrors`), never a new superclass.
- Keep interface methods free of state. If state is needed, use a JUnit extension (`@ExtendWith`) instead.
