# Cucumber BDD

## Runner

```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.practicesoftwaretesting.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "summary, io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm")
public class RunCucumberIT {}
```

The tag filter and parallelism live in `junit-platform.properties`, so `-D` can override them. Use `summary`, not `pretty`: pretty output interleaves when scenarios run in parallel.

## Writing features

```gherkin
@regression
Feature: Login
  As a customer of the Practice Software Testing shop
  I want to log in with my email and password
  So that I can access my account

  Background:
    Given I am on the login page

  Scenario Outline: Invalid login input is rejected: <case>
    When I log in with email "<email>" and password "<password>"
    Then I should see the "<field>" error "<error>"
    And I should still be on the login page

    Examples:
      | case               | email               | password | field    | error                      |
      | too-short password | someone@example.com | ab       | password | Password length is invalid |
```

- Write declaratively: "I send a contact message with the email X", not "I type X in the email field and click Send".
- Use the user's language ("I", "my message"), present tense in `When`, observable outcomes in `Then`.
- Put `<case>` in Scenario Outline names, so every example has a readable name in Allure.
- Explain non-obvious data choices with a `#` comment above the scenario (e.g. why an account is non-existent).
- Group features by capability: `features/contact/`, `features/auth/`.

## Writing steps

- Step classes take `ScenarioContext` (and other injected holders) in the constructor. They hold no static state.
- State that must survive between steps of a scenario (e.g. the registered `Customer`) goes in an instance field of the step class, or in an injected holder when several step classes need it.
- Reuse generic steps from `CommonSteps` (`I should see the {string} error {string}`, `I should see the following errors:`) before adding new ones.
- Use Cucumber expressions (`{string}`, `{int}`, `item(s)`), not regular expressions.
- Convert tables to records or `List<String>`, not raw `DataTable` handling scattered across steps.

## Tags

| Tag           | Meaning                                                    |
|---------------|------------------------------------------------------------|
| `@regression` | Every feature (feature-level tag)                          |
| `@smoke`      | Critical happy path; must stay fast and green              |
| `@wip`        | Work in progress; excluded by the default filter           |
