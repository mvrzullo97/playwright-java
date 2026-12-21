Feature: Sign-in
  As an on-line Customer,
  I want register my account and check if the operation is successfully,
  After the registration, I want check if the user can log in with his credentials
  Alessio is a new on-line customer not registered yet

  Rule: in order to verify the functionalities of registration account
  Background:
    Given a Customer is on the Home Page
    And he goes to Login Page

  Scenario: try to log in with invalid credentials
    When he inserts invalid credentials
    And tries to submit the form
    Then an error message "Invalid email or password" should be displayed

  Scenario Outline: try to log in without compiling all mandatory filed
    When he inserts invalid credentials
    And he deletes the field "<Field>"
    And tries to submit the form
    Then an error message "<Error message>" should be displayed
    Examples:
      | Field           | Error message        |
      | Your email      | Email is required    |
      | Your password   | Password is required |

  Scenario: register a new account from zero
    And he goes to the Registration Page
    When he compiles correctly the Registration Form
    And submits the Registration Form
    Then the Login Page should be displayed

  Scenario Outline: check registration mandatory field "<Field>"
    And he goes to the Registration Page
    When he compiles correctly the Registration Form
    And he clears the registration field "<Field>"
    And submits the Registration Form
    Then the registration error "<Error>" should be displayed
    Examples:
      | Field         | Error                     |
      | First name    | First name is required    |
      | Last name     | Last name is required     |
      | Date of Birth | Date of Birth is required |
      | Country       | Country is required       |
      | Postal code   | Postcode is required      |
      | House number  | House number is required  |
      | Phone         | Phone is required.        |
      | Email address | Email is required         |
      | Password      | Password is required      |

  Scenario Outline: check registration field validation for "<Field>"
    And he goes to the Registration Page
    When he compiles correctly the Registration Form
    And he sets the registration field "<Field>" to "<Value>"
    And submits the Registration Form
    Then the registration error "<Error>" should be displayed
    Examples:
      | Field         | Value | Error                                       |
      | Email address | bad   | Email format is invalid                     |
      | Password      | abc   | Password must be minimal 6 characters long. |

  Scenario: a customer under 18 cannot register
    And he goes to the Registration Page
    When he compiles the Registration Form with a date of birth of 17 years ago
    And submits the Registration Form
    Then the registration error "Customer must be 18 years old." should be displayed

  Scenario: an email already registered cannot be used again
    Given an account already exists
    And he goes to the Registration Page
    When he compiles the Registration Form with the same email
    And submits the Registration Form
    Then the page URL should end with "/auth/register"

  Scenario: request a password reset without an email
    When he goes to the Forgot Password Page
    And he requests a password reset for ""
    Then an error message "Email is required" should be displayed

  Scenario: request a password reset for an email that is not registered
    When he goes to the Forgot Password Page
    And he requests a password reset for "nobody-registered@example.com"
    Then an error message "The selected email is invalid." should be displayed

  Scenario: request a password reset with an invalid email format
    When he goes to the Forgot Password Page
    And he requests a password reset for "not-an-email"
    Then the email field should be marked as invalid

    Scenario: data preparation to use valid credentials
      Given a new random customer registers your account and logs in
      Then a Customer is on the Home Page
