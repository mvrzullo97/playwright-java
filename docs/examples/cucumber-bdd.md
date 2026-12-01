# Cucumber BDD

Cucumber runs on the JUnit Platform and is picked up by failsafe through `RunCucumberIT`. Step definitions reuse the **same workflows and page objects** as the JUnit ITs. Only the lifecycle differs: `@UsePlaywright` is a JUnit Jupiter extension, so Cucumber gets its own `ScenarioContext`.

## Runner

```java
package com.practicesoftwaretesting.bdd;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.practicesoftwaretesting.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")
public class RunCucumberIT {}
```

`src/test/resources/junit-platform.properties` holds the default filter. The file has the lowest precedence, so `-Dcucumber.filter.tags=...` overrides it. `@ConfigurationParameter` would not be overridable that way.

```properties
cucumber.filter.tags=not @wip
```

## ScenarioContext: one context and page per scenario, injected by PicoContainer

```java
package com.practicesoftwaretesting.bdd;

public class ScenarioContext {
    // One Playwright + Browser per thread: Playwright objects are not thread-safe.
    private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(ScenarioContext::launch);

    private BrowserContext context;
    private Page page;

    private static Browser launch() {
        var playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        var headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        return playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
    }

    void open() {
        context = BROWSER.get().newContext(new Browser.NewContextOptions()
                .setBaseURL(PlaywrightConfig.BASE_URL).setViewportSize(1440, 900));
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
    }

    Path closeWithTrace(String name) {
        var zip = Path.of("target", "traces", name.replaceAll("\\W+", "_") + ".zip");
        context.tracing().stop(new Tracing.StopOptions().setPath(zip));
        context.close();
        return zip;
    }

    public Page page() { return page; }
}
```

## Hooks: the same cross-cutting behaviour as the JUnit interfaces

```java
package com.practicesoftwaretesting.bdd.hooks;

public class PlaywrightHooks {
    private final ScenarioContext ctx;

    public PlaywrightHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before
    public void openBrowserContext() {
        ctx.open();
    }

    @After
    public void attachEvidenceAndClose(Scenario scenario) {
        AllureAttachments.screenshot(ctx.page(), "Final screenshot");
        var trace = ctx.closeWithTrace(scenario.getName());
        if (scenario.isFailed()) {
            AllureAttachments.trace(trace);
        }
    }
}
```

## Steps: thin, one workflow call per step, assertions only in `Then`

```java
package com.practicesoftwaretesting.bdd.steps;

public class CartSteps {
    private final ScenarioContext ctx;

    public CartSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("a guest is browsing the catalogue")
    public void aGuestIsBrowsing() {
        new HomePage(ctx.page()).open();
    }

    @When("they add {string} to the cart")
    public void theyAddToTheCart(String productName) {
        new CartWorkflow(ctx.page()).addToCart(productName);
    }

    @Then("the cart shows {int} item(s)")
    public void theCartShows(int quantity) {
        assertThat(new NavBar(ctx.page()).cartQuantity()).hasText(String.valueOf(quantity));
    }
}
```

## Feature-writing rules

- Use declarative steps ("they add X to the cart"), not imperative ones ("click the Add button").
- One `When` per scenario. Put data in step parameters or `Examples:` tables, never hard-coded in glue.
- Share state between step classes only through PicoContainer-injected objects (`ScenarioContext`, or a `ScenarioData` holder). Never through static fields.
- Group features by capability: `features/cart/`, `features/auth/`, `features/checkout/`.
