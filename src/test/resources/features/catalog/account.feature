Feature: a registered customer should be able to navigate on:
  Favorites list
  Profile
  Invoices
  Messages

  Scenario: a registered customer should be able to go in his profile and modify the password
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he clicks on Profile
    Then the profile's details should be displayed

  Scenario Outline: a registered customer should be able to update all profile fields
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he clicks on Profile
    And he updates the "<Field Name>"
    And he clicks on Update button
    Then the alert update message "Your profile is successfully updated!" should be displayed
    Examples:
      | Field Name    |
      | First name    |
      | Last name     |
      | Email address |
      | Phone         |
      | Street        |
      | Postal code   |
      | City          |
      | State         |
      | Country       |

    Scenario: a registered customer should be able to update his password
      Given a new random customer registers your account and logs in
      And he goes to Account Page
      When he clicks on Profile
      And he updates the password
      Then the alert password message "Your password is successfully updated!" should be displayed
