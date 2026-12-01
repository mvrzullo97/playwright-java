@regression
Feature: Login
  As a customer of the Practice Software Testing shop
  I want to log in with my email and password
  So that I can access my account

  Background:
    Given I am on the login page

  # ---------- validation ----------

  Scenario: Submitting an empty form shows "required" errors for email and password
    When I submit the login form without credentials
    Then I should see the "email" error "Email is required"
    And I should see the "password" error "Password is required"

  # The unknown account does not exist on purpose, so no real demo account gets locked out
  Scenario Outline: Invalid login input is rejected: <case>
    When I log in with email "<email>" and password "<password>"
    Then I should see the "<field>" error "<error>"
    And I should still be on the login page

    Examples:
      | case                 | email                            | password        | field    | error                      |
      | invalid email format | not-an-email                     | Pw-Test-8472!xQ | email    | Email format is invalid    |
      | too-short password   | someone@example.com              | ab              | password | Password length is invalid |
      | unknown credentials  | nobody.loginformtest@example.com | WrongPassword1! | login    | Invalid email or password  |

  # ---------- behaviour ----------

  Scenario: The eye button toggles password visibility
    When I type the password "secret123"
    Then the password should be hidden
    When I toggle the password visibility
    Then the password should be visible
    When I toggle the password visibility
    Then the password should be hidden

  # A fresh user is registered via the API, because the shared demo accounts
  # (e.g. customer@practicesoftwaretesting.com) can be locked by other people's failed attempts
  @smoke
  Scenario: A registered customer logs in and lands on "My account"
    Given I am a registered customer
    When I log in with my credentials
    Then I should be on my account page
    And I should see my name in the navigation menu
