# CLAUDE.md

UI test automation for **https://practicesoftwaretesting.com** (Toolshop demo; API at `https://api.practicesoftwaretesting.com`).
There is no application code here; everything lives under `src/test`.

## Stack & decisions

| Concern        | Decision                                                                       |
|----------------|--------------------------------------------------------------------------------|
| Language       | Java 25: `record` for domain models, `var` for locals                           |
| Browser driver | Playwright for Java                                                            |
| Spec & runner  | **Cucumber BDD only** (Cucumber 8 on the JUnit Platform). No plain JUnit tests  |
| Assertions     | Playwright `assertThat` for UI state, AssertJ `then(...)` for data              |
| Reporting      | Allure 3 (`allure-cucumber8-jvm`, `allure-maven`)                               |
| Build          | Maven; every test is an **integration test** run by `maven-failsafe-plugin`     |
| Execution      | Scenarios run in parallel (4 threads); chromium by default, cross-browser profile |

## Commands

```sh
mvn clean verify                                     # all scenarios on chromium + Allure report
mvn clean verify -Pcross-browser                     # chromium, firefox, webkit
mvn verify -Dbrowser=firefox -Dheadless=false        # one browser, headed
mvn verify -Dcucumber.filter.tags="@smoke"           # by tag (default filter: not @wip)
mvn verify -Dcucumber.filter.name="eye button"       # by scenario-name regex
mvn allure:serve                                     # open the report from target/allure-results
```

- The only runner is `RunCucumberIT`; failsafe picks it up as `*IT`. Surefire is skipped.
- `allure:report` is bound to `post-integration-test`, so the report is built even when scenarios fail. `verify` still fails the build afterwards. The report is written to `target/site/allure-maven-plugin/`.
- pom details (failsafe, AspectJ agent for `@Step`, cross-browser profile): [docs/examples/maven-failsafe-allure.md](docs/examples/maven-failsafe-allure.md)

## Architecture: three layers, one direction

```
step definition  ->  workflow  ->  page object / component object
```

| Layer                | Responsibility                                                         | Must NOT                                   |
|----------------------|------------------------------------------------------------------------|--------------------------------------------|
| **Step definition**  | Translate Gherkin: build domain data, call one workflow, or assert      | contain locators or raw `page.*` calls     |
| **Workflow**         | A business action, possibly across pages (`send(message)`, `loginAs`)   | assert, or know about locators             |
| **Page object**      | One page: its locators and the actions on it                           | assert                                     |
| **Component object** | One reusable UI piece (`NavBar`, `PasswordInput`, `FieldErrors`)       | assume which page hosts it                 |

- Pages and components take a `Page` (or a root `Locator`) in the constructor. Component locators are scoped to their root.
- A page **composes** its components (`loginPage.password()`). It never extends them.
- Actions return a page, a component, or a domain `record`. Query methods return a `Locator` so steps can use web-first assertions.
- Workflow methods carry Allure `@Step("...")`, so the report reads as business steps.
- Walkthrough with the real classes: [docs/examples/three-layer-architecture.md](docs/examples/three-layer-architecture.md)

```
src/test/java/com/practicesoftwaretesting/
  config/       PlaywrightConfig: URLs, browser, headless, context options
  support/      AllureAttachments
  domain/       records: Customer, Address, ContactMessage, Attachment
  api/          UserApi (test data via REST)
  pages/        ContactPage, LoginPage, AccountPage
  components/   NavBar, PasswordInput, FieldErrors
  workflows/    ContactWorkflow, AuthWorkflow
  bdd/          RunCucumberIT, ScenarioContext, *Hooks
  bdd/steps/    CommonSteps (shared form validation), ContactSteps, LoginSteps
src/test/resources/features/<capability>/*.feature
src/test/resources/junit-platform.properties   # tag filter + parallelism
```

## Lifecycle: no base class, one hook class per concern

- `@UsePlaywright` is a JUnit Jupiter extension and cannot drive Cucumber. **`ScenarioContext` replaces it.** PicoContainer injects it into hooks and steps.
- One `Playwright` + `Browser` per worker thread (Playwright isn't thread-safe). Each scenario gets a fresh `BrowserContext` + `Page`. `api()` gives a lazily created `APIRequestContext`.
- Cross-cutting behaviour is **composed**, never inherited: each concern is its own hook class.

| Hook class             | Does                                                      | Order (`@Before` low→high, `@After` high→low) |
|------------------------|-----------------------------------------------------------|-----------------------------------------------|
| `PlaywrightHooks`      | open/close context, Allure `browser` parameter            | 0 (outermost)                                  |
| `TracingHooks`         | trace **every** scenario, attach `trace.zip` to Allure     | 10                                            |
| `FinalScreenshotHooks` | full-page final screenshot, attached to Allure            | 20 (`@After` only)                            |

- A new concern means a new small `*Hooks` class with its own `order` (and a tag expression if it is opt-in). Never a superclass.
- Details: [docs/examples/lifecycle-and-hooks.md](docs/examples/lifecycle-and-hooks.md)

## Cucumber BDD

- Features describe user goals in business language, not clicks. One behaviour per scenario. Use `Background` only for real shared preconditions.
- Prefer one `When` per scenario. Put data in step parameters or `Examples:` tables.
- Steps are thin: construct a record, call a workflow, or assert through a page/component `Locator`.
- Share state only through PicoContainer-injected objects, never static fields. Steps must be parallel-safe.
- Tags: `@regression` on every feature, `@smoke` on the critical happy path, `@wip` excluded by default.
- Examples & rules: [docs/examples/cucumber-bdd.md](docs/examples/cucumber-bdd.md)

```gherkin
Scenario: An invalid email address is rejected
  When I send a contact message with the email "not-an-email"
  Then I should see the "email" error "Email format is invalid"
```

## Locators: strict priority

1. `getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Send"))`
2. `getByLabel("Email address")`
3. `getByText("Thanks for your message! ...")`
4. `getByTestId("email-error")`: `data-test` attribute, set via `selectors().setTestIdAttribute`
5. CSS, as a **last resort only**, with a `// why:` comment (e.g. `app-password-input`, whose eye button has no name)

- Never use XPath, positional selectors (`nth`, `:nth-child`), or generated class names.
- Narrow by chaining from a component root or with `filter(...)`, not with longer selectors.
- Check the accessible names with `locator.ariaSnapshot()` before falling back to test ids.

## Waiting: never `Thread.sleep`

- Rely on Playwright's auto-waiting (actions and `assertThat`). Don't add `waitForTimeout`, `waitForSelector`, or `NETWORKIDLE`.
- When an action triggers a request the scenario depends on, wait for that response:

```java
var response = page.waitForResponse(
        r -> r.url().contains("/products/search") && r.ok(),
        () -> searchBox.press("Enter"));
```

- Patterns: [docs/examples/waiting-and-test-data.md](docs/examples/waiting-and-test-data.md)

## Assertions

- UI state: `PlaywrightAssertions.assertThat(locator | page)`, statically imported. It retries until the timeout.
- Data (records, API responses): AssertJ **`BDDAssertions.then(...)`**, which avoids the `assertThat` name clash.
- Never `assertTrue(locator.isVisible())`, because it does not retry.
- Assertions live in `Then` steps (and in API setup helpers). Never in pages, components, or workflows.

## Test data & isolation

- **Never use the shared demo accounts.** Other users can lock them. `UserApi.registerRandomCustomer()` registers a fresh `UUID`-email user through `POST /users/register`.
- Negative login scenarios use a deliberately non-existent account.
- Set up through the API and verify through the UI. Scenarios are independent: no ordering, no shared data.
- Contact happy paths send **real messages** to the live demo; the whole suite depends on the site being up.

## Code style

- `var` for locals whose type is obvious. Use explicit types on fields and signatures.
- Records are immutable. Derive variants with `withX(...)` methods (`ContactMessage.valid().withEmail("x")`).
- No hard-coded absolute URLs. Use `page.navigate("/contact")`, resolved against `PlaywrightConfig.BASE_URL`.
- Comments only for *why*. A `// why:` comment is required for any CSS locator or non-obvious wait.
