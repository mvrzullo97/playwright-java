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

  Scenario Outline: a registered customer should be able to open each section of his account
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he opens the "<Section>" section of the account
    Then the page URL should end with "<URL>"
    Examples:
      | Section   | URL                |
      | Favorites | /account/favorites |
      | Profile   | /account/profile   |
      | Invoices  | /account/invoices  |
      | Messages  | /account/messages  |

  Scenario Outline: a new customer should have an empty favourites/messages list
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he opens the "<Section>" section of the account
    Then the empty message "<Message>" should be displayed
    Examples:
      | Section   | Message                    |
      | Favorites | There are no favorites yet.|
      | Messages  | There are no messages yet. |

  Scenario: an updated profile field should be kept after reloading the page
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he clicks on Profile
    And he updates the "First name"
    And he clicks on Update button
    And the alert update message "Your profile is successfully updated!" should be displayed
    And he reloads the page
    Then the "First name" field should contain "Updated field"

  Scenario: the password should not be updated with a wrong current password
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he clicks on Profile
    And he updates the password using a wrong current password
    Then the error password message "Your current password does not matches with the password." should be displayed

  Scenario: the password should not be updated when the confirmation does not match
    Given a new random customer registers your account and logs in
    And he goes to Account Page
    When he clicks on Profile
    And he updates the password with a confirmation that does not match
    Then the error password message "The new password field confirmation does not match." should be displayed

  Scenario: a completed order appears in the invoices
    Given a new random customer registers your account and logs in
    And he completes an order for "Claw Hammer" paying with "Cash on Delivery"
    And he goes to Account Page
    When he opens the "Invoices" section of the account
    Then the invoice of the order should be displayed with total "$11.48"

  Scenario: a registered customer should be able to sign out
    Given a new random customer registers your account and logs in
    When he signs out
    Then the Login Page should be displayed
