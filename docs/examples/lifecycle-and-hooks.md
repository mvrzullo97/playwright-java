# Lifecycle & cross-cutting hooks (Cucumber)

The project is Cucumber-only, so `@UsePlaywright`, which is a JUnit Jupiter extension, is not used. Its job is done by:

- `bdd/ScenarioContext`: the Playwright objects. Injected by PicoContainer, one instance per scenario.
- `bdd/*Hooks`: one class per cross-cutting concern, composed by Cucumber. There is no base class.

## ScenarioContext: thread-confined browsers, per-scenario context

```java
public class ScenarioContext {
    private static final Set<Playwright> STARTED = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<Playwright> PLAYWRIGHT = ThreadLocal.withInitial(ScenarioContext::startPlaywright);
    private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(() -> PlaywrightConfig.launch(PLAYWRIGHT.get()));

    private BrowserContext context;
    private Page page;
    private APIRequestContext api;            // lazily created, disposed in close()

    void open()  { context = BROWSER.get().newContext(PlaywrightConfig.contextOptions()); page = context.newPage(); }
    void close() { /* dispose api, close context */ }
    static void closeAll() { STARTED.forEach(Playwright::close); }   // @AfterAll

    public Page page() { return page; }
    public BrowserContext browserContext() { return context; }
    public APIRequestContext api() { ... }   // baseURL = PlaywrightConfig.API_URL
}
```

- **Why ThreadLocal:** scenarios run in parallel (`junit-platform.properties`), and Playwright objects must stay on the thread that created them. A scenario always runs entirely on one thread.
- `selectors().setTestIdAttribute("data-test")` is set once per `Playwright` instance.
- All `Playwright` instances are tracked and closed in `@AfterAll`, so no driver processes leak.

## Hooks: one concern per class, ordered explicitly

```java
public class TracingHooks {
    private final ScenarioContext ctx;
    public TracingHooks(ScenarioContext ctx) { this.ctx = ctx; }

    @Before(order = 10)
    public void startTracing() {
        ctx.browserContext().tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(true).setSources(true));
    }

    @After(order = 10)
    public void stopTracing(Scenario scenario) {
        var zip = Path.of("target", "traces", uniqueName(scenario) + ".zip");
        ctx.browserContext().tracing().stop(new Tracing.StopOptions().setPath(zip));
        AllureAttachments.trace(zip);
    }
}
```

| Order | `@Before` (runs low → high)          | `@After` (runs high → low)              |
|------:|--------------------------------------|-----------------------------------------|
| 0     | `PlaywrightHooks`: open context        | `PlaywrightHooks`: close context (last)   |
| 10    | `TracingHooks`: start trace            | `TracingHooks`: stop + attach trace       |
| 20    | –                                    | `FinalScreenshotHooks`: screenshot (first) |

`PlaywrightHooks` also adds an Allure `browser` parameter and suffixes the Allure `historyId` with the browser name. Without that suffix, cross-browser runs of the same scenario would show up as retries.

## Adding a concern

1. Create `bdd/<Concern>Hooks` with a constructor that takes `ScenarioContext`.
2. Pick an `order` that keeps it inside `PlaywrightHooks` (between 1 and 99).
3. Make it opt-in with a tag expression if it isn't universal: `@After(value = "@captures-console", order = 15)`.
4. Put reusable Allure plumbing in `support/AllureAttachments`, not in the hook.

## Allure 3 API notes (allure-java 3.x)

- `Allure.attachment(name, type, inputStream, AttachmentOptions.withFileExtension(".png"))` (the 2.x `addAttachment` is gone).
- `Allure.getLifecycle().updateTest(result -> ...)` (the 2.x `updateTestCase` is gone).
