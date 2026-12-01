@regression
Feature: Contact form
  As a visitor of the Practice Software Testing shop
  I want to send a message through the contact form
  So that I can get in touch with customer support

  Background:
    Given I am on the contact page

  # ---------- validation ----------

  Scenario: Submitting an empty form shows a "required" error for every mandatory field
    When I send the contact form without filling it in
    Then I should see the following errors:
      | field      | message                |
      | first-name | First name is required |
      | last-name  | Last name is required  |
      | email      | Email is required      |
      | subject    | Subject is required    |
      | message    | Message is required    |

  Scenario: An invalid email address is rejected
    When I send a contact message with the email "not-an-email"
    Then I should see the "email" error "Email format is invalid"

  Scenario: A message shorter than 50 characters is rejected
    When I send a contact message of 49 characters
    Then I should see the "message" error "Message must be minimal 50 characters"

  Scenario: A non-empty .txt attachment is rejected
    When I send a contact message with the attachment "notes.txt" containing "some content"
    Then I should see the "attachment" error "File should be empty."

  Scenario: The subject dropdown offers all expected options
    Then the subject dropdown should offer the following options:
      | Customer service   |
      | Webmaster          |
      | Return             |
      | Payments           |
      | Warranty           |
      | Status of my order |

  # ---------- happy paths (each sends a real message to the demo site) ----------

  @smoke
  Scenario: A valid form is submitted successfully
    When I send a valid contact message
    Then my message should be sent successfully

  Scenario: A message of exactly 50 characters is accepted (boundary)
    When I send a contact message of 50 characters
    Then I should not see the "message" error
    And my message should be sent successfully

  Scenario: An empty .txt attachment is accepted
    When I send a contact message with the empty attachment "empty.txt"
    Then I should not see the "attachment" error
    And my message should be sent successfully
