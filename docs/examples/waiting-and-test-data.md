# Waiting & test data

## Waiting: pick the first option that fits

| Situation                                        | Use                                                        |
|--------------------------------------------------|------------------------------------------------------------|
| Click, fill, or check an element                  | Nothing: actions auto-wait for actionability                |
| Verify text, visibility, count, or URL            | `assertThat(locator).hasText(...)` / `assertThat(page).hasURL(...)` |
| An action fires a request the test depends on     | `page.waitForResponse(predicate, action)`                   |
| An action opens a popup or download               | `page.waitForPopup(action)` / `page.waitForDownload(action)` |
| A known-slow element                               | Raise the timeout on *that* assertion only                  |

```java
// Wait for the API call the click triggers, then use its payload.
var response = page.waitForResponse(
        r -> r.url().contains("/products/search") && r.request().method().equals("GET") && r.ok(),
        () -> page.getByTestId("search-submit").click());
then(response.status()).isEqualTo(200);

// Per-assertion timeout instead of a global bump.
assertThat(page.getByRole(AriaRole.ALERT))
        .hasText("Payment was successful", new LocatorAssertions.HasTextOptions().setTimeout(15_000));

// Count of results after filtering: retries until it matches.
assertThat(page.getByTestId("product-name")).hasCount(9);
```

Forbidden: `Thread.sleep`, `page.waitForTimeout`, polling loops around `isVisible()`, and `NETWORKIDLE` as a generic wait.

## Test data via the API

```java
package com.practicesoftwaretesting.api;

public class UserApi {
    private final APIRequestContext api;

    public UserApi(APIRequestContext api) {
        this.api = api;   // baseURL = PlaywrightConfig.API_URL
    }

    public Customer registerRandomCustomer() {
        var customer = Customer.random();
        var a = customer.address();
        var response = api.post("/users/register", RequestOptions.create().setData(Map.of(
                "first_name", customer.firstName(), "last_name", customer.lastName(),
                "dob", "1990-01-01", "phone", "0123456789",
                "email", customer.email(), "password", customer.password(),
                "address", Map.of("street", a.street(), "city", a.city(), "state", a.state(),
                        "country", a.country(), "postal_code", a.postalCode()))));
        then(response.status()).as(response.text()).isEqualTo(201);
        return customer;
    }

    public String loginToken(Customer customer) {
        var response = api.post("/users/login", RequestOptions.create()
                .setData(Map.of("email", customer.email(), "password", customer.password())));
        then(response.ok()).as(response.text()).isTrue();
        return JsonParser.parseString(response.text()).getAsJsonObject().get("access_token").getAsString();
    }
}
```

## Skip the login UI when it isn't under test

```java
var token = new UserApi(api).loginToken(customer);
page.navigate("/");
page.evaluate("t => localStorage.setItem('auth-token', t)", token);
page.reload();
```

## Rules

- Each test creates its own data. Never depend on data that another test created or that already exists on the demo site, except for catalogue products.
- Random values come from a `UUID` in the domain record factories (`Customer.random()`), not from ad-hoc helpers in tests.
- API helpers may assert on the HTTP status (setup must fail loudly). UI page objects never assert.
- Don't clean up through the UI. The demo resets itself; if cleanup is ever needed, do it through the API in `@AfterEach`.
