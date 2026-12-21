Feature: Contact Form

  Scenario: compile correctly the form and submit
    Given a Customer is on the Home Page
    And he goes to Contact Page
    When he compiles correctly the contact form
    And he submits the contact form
    Then the contact message "Thanks for your message! We will contact you shortly." should be displayed

  Scenario Outline: check contact form mandatory fields
    Given a Customer is on the Home Page
    And he goes to Contact Page
    When he compiles correctly the contact form
    And he deletes the contact field "<Contact Field>"
    And he submits the contact form
    Then the error message "<Error Message>" should be displayed
    Examples:
      |Contact Field|Error Message|
      |First name   |First name is required|
      |Last name    |Last name is required|
      |Email address|Email is required|
      |Message *    |Message is required|

  Scenario: the subject of the contact form is mandatory
    Given a Customer is on the Home Page
    And he goes to Contact Page
    When he compiles the contact form without a subject
    And he submits the contact form
    Then the error message "Subject is required" should be displayed

  Scenario: a non-empty attachment is rejected
    Given a Customer is on the Home Page
    And he goes to Contact Page
    When he compiles correctly the contact form
    And he attaches a file that is not empty
    And he submits the contact form
    Then the error message "File should be empty." should be displayed

  Scenario Outline: check contact form field validation for "<Contact Field>"
    Given a Customer is on the Home Page
    And he goes to Contact Page
    When he compiles correctly the contact form
    And he sets the contact field "<ContactField>" to "<Value>"
    And he submits the contact form
    Then the error message "<Error Message>" should be displayed
    Examples:
      | ContactField | Value        | Error Message                        |
      | Email address | not-an-email | Email format is invalid              |
      | Message *     | too short    | Message must be minimal 50 characters |
