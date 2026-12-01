# CLAUDE.md

UI test automation for **https://practicesoftwaretesting.com** (Toolshop demo; API at `https://api.practicesoftwaretesting.com`).
There is no application code here; everything lives under `src/test`.

## Stack & decisions

| Concern        | Decision                                                                   |
|----------------|----------------------------------------------------------------------------|
| Language       | Java 21: `record` for domain models, `var` for locals                       |
| Browser driver | Playwright for Java                                                        |
| Runner         | JUnit 5 (`@UsePlaywright`) + Cucumber BDD on the JUnit Platform             |
| Assertions     | Playwright `assertThat` for UI state, AssertJ `then(...)` for data          |
| Reporting      | Allure (`allure-junit5`, `allure-cucumber7-jvm`)                            |
| Build          | Maven; every test is an **integration test** run by `maven-failsafe-plugin` |

## Commands

```sh
mvn clean verify                                  # all ITs + Allure report (target/site/allure-maven-plugin)
mvn verify -Dit.test=CheckoutIT                   # one JUnit IT class
mvn verify -Dit.test=RunCucumberIT -Dcucumber.filter.tags="@smoke"
mvn allure:serve                                  # open the report from target/allure-results
```

- Test classes end in `*IT` (the failsafe default). Surefire runs nothing.
- `allure:report` is bound to `post-integration-test`, so the report is built even when tests fail. `verify` still fails the build afterwards.
- pom setup (failsafe, AspectJ agent for `@Step`, Allure plugin): [docs/examples/maven-failsafe-allure.md](docs/examples/maven-failsafe-allure.md)

## Architecture: three layers, one direction

```
test (JUnit *IT / Cucumber steps)  ->  workflow  ->  page object / component object
```

| Layer                                 | Responsibility                                                      | Must NOT                                    |
|---------------------------------------|---------------------------------------------------------------------|---------------------------------------------|
| **Test / step definition**            | Intent: arrange data, call workflows, assert                         | contain locators or raw `page.*` calls      |
| **Workflow**                          | A business action across pages (`loginAs`, `addToCart`, `checkout`) | assert, or know about locators              |
| **Page object**                       | One page: its locators and the actions on it                        | assert, or navigate to other pages' internals |
| **Component object**                  | One reusable UI piece (`NavBar`, `ProductCard`, `Modal`)            | assume which page hosts it                  |

- Pages and components get a `Page` or a root `Locator` through the constructor. Component locators are scoped to that root.
- A page **composes** its components (`homePage.navBar()`). It never extends them.
- Actions return the next page object, a component, or a domain `record`. Query methods return a `Locator` so tests can use web-first assertions.
- Workflow methods carry Allure `@Step("...")`, so the report reads as business steps.
- Full example (page + component + workflow + test): [docs/examples/three-layer-architecture.md](docs/examples/three-layer-architecture.md)

```
src/test/java/com/practicesoftwaretesting/
  config/       PlaywrightConfig (OptionsFactory)
  support/      TakesFinalScreenshot, WithTracing, AllureAttachments
  domain/       records: Product, Customer, Address
  api/          UserApi (test data via REST)
  pages/        HomePage, LoginPage, ProductPage, CheckoutPage
  components/   NavBar, ProductCard, Modal
  workflows/    AuthWorkflow, CartWorkflow, CheckoutWorkflow
  tests/        *IT (JUnit)
  bdd/          RunCucumberIT, ScenarioContext, hooks/, steps/
src/test/resources/features/   *.feature (one folder per capability)
```

## Lifecycle: `@UsePlaywright`, no base class

- Each JUnit IT is annotated `@UsePlaywright(PlaywrightConfig.class)` and receives `Page`, `BrowserContext`, or `APIRequestContext` as method parameters.
- **No `BaseTest`.** Shared behaviour is opt-in through interfaces with `default` `@BeforeEach`/`@AfterEach` methods (composition over inheritance).

```java
@UsePlaywright(PlaywrightConfig.class)
class CartIT implements TakesFinalScreenshot, WithTracing {
    @Test
    void guestCanAddAProductToTheCart(Page page) {
        var added = new CartWorkflow(page).addToCart("Combination Pliers");
        assertThat(new NavBar(page).cartQuantity()).hasText("1");
        then(added.name()).isEqualTo("Combination Pliers");
    }
}
```

- `PlaywrightConfig` sets `baseUrl`, `testIdAttribute("data-test")`, and headless (overridable with `-Dheadless=false`).
- Keep `Options.setTrace(...)` OFF. `WithTracing` owns tracing so that it can attach the trace to Allure.
- Cross-cutting interfaces and the config: [docs/examples/lifecycle-and-cross-cutting.md](docs/examples/lifecycle-and-cross-cutting.md)

## Cucumber BDD

- Write features in business language (Given/When/Then about the user's goal, not clicks). One behaviour per scenario. Use `Background` only for real shared preconditions.
- Step definitions are thin: one workflow call plus an assertion. Steps never touch locators.
- Tags: `@smoke`, `@regression`, and `@wip` (`not @wip` is the default filter in `junit-platform.properties`).
- Cucumber cannot use `@UsePlaywright`. A PicoContainer-injected `ScenarioContext` owns the context and page per scenario. Hooks reuse the same `AllureAttachments` helpers that the JUnit interfaces use.
- Runner, hooks and steps: [docs/examples/cucumber-bdd.md](docs/examples/cucumber-bdd.md)

```gherkin
Feature: Shopping cart
  Scenario: A guest adds a product to the cart
    Given a guest is browsing the catalogue
    When they add "Combination Pliers" to the cart
    Then the cart shows 1 item
```

## Locators: strict priority

1. `getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"))`
2. `getByLabel("Email address")`
3. `getByText("Proceed to checkout")`
4. `getByTestId("product-name")` (resolves to `[data-test=product-name]`)
5. CSS class, as a **last resort only**, with a `// why:` comment

- Never use XPath, positional selectors (`nth`, `:nth-child`), or generated class names.
- Narrow with `filter(new Locator.FilterOptions().setHasText(...))` or by chaining from a component root, not with longer selectors.

## Waiting: never `Thread.sleep`

- Rely on Playwright's auto-waiting (actions and `assertThat`). Don't add `waitForSelector` or `waitForTimeout`.
- When an action triggers an async call that the test depends on, wait for that response:

```java
var response = page.waitForResponse(
        r -> r.url().contains("/products/search") && r.ok(),
        () -> searchBox.press("Enter"));
```

- Don't use `page.waitForLoadState(NETWORKIDLE)` as a general wait. It is slow and flaky on this SPA.
- More patterns: [docs/examples/waiting-and-test-data.md](docs/examples/waiting-and-test-data.md)

## Assertions

- UI state: `PlaywrightAssertions.assertThat(locator)`, statically imported. These retry until the timeout.
- Data (records, API bodies, numbers): AssertJ **`BDDAssertions.then(...)`**, which avoids the `assertThat` name clash.
- Never `assertTrue(locator.isVisible())`, because it does not retry.
- Compare whole records with `usingRecursiveComparison()` rather than field by field.

## Test data & isolation

- **Never use the shared demo accounts.** Other users can lock them. Register a fresh user per test through `POST /users/register` with a `UUID` email (`UserApi.registerRandomCustomer()`).
- Do setup through the API and verify through the UI. Log in once via the API and inject the token when the login UI isn't what the test is about.
- Tests are independent and parallel-safe: no ordering, no static mutable state, no data shared between tests.
- Domain data is a `record` with static factories (`Customer.random()`).

## Code style

- `var` for locals whose type is obvious from the right-hand side. Use explicit types on fields and in signatures.
- Name tests after behaviour (`guestCanAddAProductToTheCart`) and add `@DisplayName` only when it adds information.
- No comments that restate the code. A `// why:` comment is required for any CSS locator or non-obvious wait.
- Hard-code no URLs: navigate with relative paths (`page.navigate("/auth/login")`), resolved against `baseUrl`.
