Feature: Rentals
  As a Customer,
  I want to rent heavy machinery by the hour
  So that I don't have to buy it.

  Background:
    Given a Customer is on the Home Page

  Scenario: the Rentals page lists the machines available for rent
    When he opens the category "Rentals" from the navigation bar
    Then the rental products should be:
      | Excavator |
      | Bulldozer |
      | Crane     |

  Scenario: a rental product is booked by duration instead of by quantity
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental "Excavator"
    Then the product details of "Excavator" should be displayed
    And the rental duration slider should be displayed
    And the product quantity selector should not be displayed
