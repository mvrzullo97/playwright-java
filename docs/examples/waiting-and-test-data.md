# Waiting & test data

## Waiting: pick the first option that fits

| Situation                                      | Use                                                            |
|------------------------------------------------|----------------------------------------------------------------|
| Click, fill, select, or upload                  | Nothing: actions auto-wait for actionability                    |
| Verify text, visibility, attribute, or URL      | `assertThat(locator).hasText(...)` / `assertThat(page).hasURL(...)` |
| An action fires a request the scenario needs    | `page.waitForResponse(predicate, action)`                       |
| An action opens a popup or download             | `page.waitForPopup(action)` / `page.waitForDownload(action)`    |
| A known-slow element                             | Raise the timeout on *that* assertion only                      |

```java
// Wait for the API call the click triggers, then use its payload.
var response = page.waitForResponse(
        r -> r.url().contains("/products/search") && r.request().method().equals("GET") && r.ok(),
        () -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search")).click());

// Per-assertion timeout instead of a global bump.
assertThat(page.getByRole(AriaRole.ALERT))
        .hasText("Payment was successful", new LocatorAssertions.HasTextOptions().setTimeout(15_000));

// URL checks retry too.
assertThat(page).hasURL(Pattern.compile(".*/account$"));
```

Forbidden: `Thread.sleep`, `page.waitForTimeout`, polling loops around `isVisible()`, and `NETWORKIDLE` as a generic wait.

## Test data via the API (`api/UserApi`)

```java
@Given("I am a registered customer")
public void registeredCustomer() {
    customer = new UserApi(ctx.api()).registerRandomCustomer();   // UUID email, POST /users/register
}
```

- `ScenarioContext.api()` returns an `APIRequestContext` with `baseURL = PlaywrightConfig.API_URL`. It is created lazily and disposed after the scenario.
- API helpers **may** assert on the HTTP status (setup must fail loudly, with the response body in the message). UI pages never assert.
- Random values come from domain factories (`Customer.random()`), not from ad-hoc helpers in steps.

## Skipping the login UI when it isn't under test (unverified sketch)

```java
var token = /* POST /users/login -> access_token */;
page.navigate("/");
page.evaluate("t => localStorage.setItem('auth-token', t)", token);
page.reload();
```

Check the endpoint response field and the storage key against the live site before relying on this.

## Rules

- Each scenario creates its own data. Never depend on data from another scenario or on pre-existing demo data, except for catalogue products.
- Never use the shared demo accounts. Negative login cases use a deliberately non-existent email.
- Don't clean up through the UI. The demo resets itself; if cleanup is ever needed, do it through the API in an `@After` hook.
