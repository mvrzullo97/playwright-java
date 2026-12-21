Feature: Site Navigation
  As an on-line Customer,
  I want to use the site in my language and reach its general pages,
  and I expect the private pages to be protected.

  Background:
    Given a Customer is on the Home Page

  Scenario Outline: switch the site language to "<Language>"
    When he selects the language "<Language>"
    Then the navigation bar should show "<Home>", "<Contact>" and "<Sign in>"
    Examples:
      | Language | Home    | Contact  | Sign in        |
      | DE       | Start   | Kontakt  | Einloggen      |
      | FR       | Accueil | Contact  | Se connecter   |
      | ES       | Inicio  | Contacto | Iniciar sesión |
      | NL       | Home    | Contact  | Inloggen       |

  Scenario: the selected language should be kept after reloading the page
    When he selects the language "DE"
    And he reloads the page
    Then the navigation bar should show "Start", "Kontakt" and "Einloggen"

  Scenario: a guest Customer cannot open the account page
    When he opens the URL "/account"
    Then the Login Page should be displayed

  Scenario: an unknown URL redirects to the Home Page
    When he opens the URL "/no-such-page"
    Then the page URL should end with "practicesoftwaretesting.com/"

  Scenario: open the Privacy Policy from the footer
    When he opens the Privacy Policy from the footer
    Then the page URL should end with "/privacy"
