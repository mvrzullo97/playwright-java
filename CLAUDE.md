# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A UI test-automation project (no application code) that tests the public demo shop https://practicesoftwaretesting.com with Playwright for Java. It needs Java 25 (`maven.compiler.source/target`), plus Maven, which is installed globally (there is no `mvnw` wrapper). All dependencies have `test` scope and all code lives under `src/test`.

## Commands

```sh
mvn test                                         # run everything (JUnit classes + Cucumber suite)
mvn test -Dtest=ContactFormTest                  # one JUnit class
mvn test -Dtest=LoginFormTest#methodName         # one JUnit test method
mvn test -Dtest=RunCucumberTest                  # only the Cucumber/BDD suite
mvn test -Dtest=RunCucumberTest -Dcucumber.filter.name="eye button"   # Cucumber scenarios whose name matches a regex
```

The first run downloads the Playwright browsers automatically. The Cucumber HTML report, with screenshots embedded for failed scenarios, is written to `target/cucumber-reports/cucumber.html`.

## Architecture

The same features (the Contact form and the Login form) are covered **twice, in two independent styles**:

1. **Plain JUnit 5** (`src/test/java/contact`, `src/test/java/login`): each test class manages its own Playwright lifecycle, with a static `Playwright`/`Browser` in `@BeforeAll` and a new `BrowserContext`/`Page` per test.
2. **Cucumber BDD** (`src/test/java/bdd`, with features in `src/test/resources/features`):
   - `RunCucumberTest` is a JUnit Platform `@Suite` that runs every `.feature` file using the glue package `bdd`.
   - `bdd.support.TestContext` holds the shared state. PicoContainer injects it through the constructors of the hook and step classes. Playwright and the browser are static and launched once per run (`@BeforeAll` in `Hooks`); each scenario gets its own context and page.
   - `CommonSteps` contains the generic form steps shared across features. Form-specific steps go in `ContactSteps` and `LoginSteps`.

When you add a test for a form, decide which style it belongs to. If a scenario should exist in both styles, mirror the change in the other one.

## Conventions that matter

- **Locators use `data-test` attributes.** `setTestIdAttribute("data-test")` is configured at launch, so `getByTestId("email")` resolves to `[data-test=email]`. Field validation errors follow the `<field>-error` pattern (for example `email-error`), and `CommonSteps` relies on that pattern.
- Use Playwright's web-first assertions (`PlaywrightAssertions.assertThat`) for page state rather than plain JUnit asserts.
- **Never log in with the shared demo accounts.** Other users' failed attempts can lock them. Tests that need a logged-in user register a fresh user with a random UUID email through `POST https://api.practicesoftwaretesting.com/users/register`. Negative login tests deliberately use a non-existent account.
- The "happy path" Contact tests submit real messages to the live demo site, and the whole suite depends on that site being reachable.
