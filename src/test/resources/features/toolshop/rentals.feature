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
    And he opens the rental product "Excavator"
    Then the product details of "Excavator" should be displayed
    And the rental duration slider should be displayed
    And the product quantity selector should not be displayed

  Scenario Outline: every rental product can be opened from the Rentals page
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "<RentalProduct>"
    Then the product details of "<RentalProduct>" should be displayed
    And the rental duration slider should be displayed
    Examples:
      | RentalProduct   |
      | Excavator |
      | Bulldozer |
      | Crane     |

  Scenario: a rental product can be added to the cart with the default duration
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Excavator"
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 1

  Scenario: the rental duration chosen on the slider becomes the cart quantity
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Bulldozer"
    And he sets the rental duration to 4 hours
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 4

  Scenario Outline: the rental product has a cost per hour
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "<RentalProduct>"
    Then the cost per hours "<CostPerHour>" should be displayed
    Examples:
      | RentalProduct    | CostPerHour |
      | Excavator        | $136.50     |
      | Bulldozer        | $147.50     |
      | Crane            | $153.50     |

  Scenario Outline: the rental duration change the total price
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "<RentalProduct>"
    And he sets the rental duration to <RentalDuration> hours
    And the cost per hours "<CostPerHour>" should be displayed
    Then the total price "<TotalPrice>" should be displayed
    Examples:
      | RentalProduct |RentalDuration| CostPerHour | TotalPrice |
      | Excavator     | 2            | $136.50     | $273.00    |
      | Bulldozer     | 3            | $147.50     | $442.50    |
      | Crane         | 8            | $153.50     | $1228.00   |

  Scenario: a rental product and a regular product can be in the cart together
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Excavator"
    And he sets the rental duration to 5 hours
    And he adds product to the cart
    And he goes to Home Page
    And he selects "Bolt Cutters"
    And he adds product to the cart
    And he goes to Cart Page
    Then the cart line price of "Bolt Cutters" should be "48.41"
    And the cart line price of "Excavator" should be "682.50"

  Scenario: the Rentals category has its own page
    When he opens the category "Rentals" from the navigation bar
    Then the page URL should end with "/rentals"

  Scenario: rental products are not listed in the regular product search
    When he searches for "Excavator"
    Then no product should be displayed
    And the message "There are no products found." should be displayed

  Scenario: changing the rental hours in the cart updates the line price and the total
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Excavator"
    And he adds product to the cart
    And he goes to Cart Page
    And he changes the cart quantity of "Excavator" to "3"
    Then the cart alert message "Product quantity updated." should be displayed
    And the cart line price of "Excavator" should be "$409.50"
    And the cart total should be "$409.50"

  Scenario: deleting the only rental product empties the cart
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Crane"
    And he adds product to the cart
    And he goes to Cart Page
    And he deletes the product form the cart
    Then the cart alert message "Product deleted." should be displayed
    And the cart empty message "The cart is empty. Nothing to display." should be displayed
    And the cart icon should not be visible

  Scenario: a guest Customer can check out a rental product
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Bulldozer"
    And he sets the rental duration to 2 hours
    And he adds product to the cart
    And he goes to Cart Page
    And he proceeds to checkout
    Then a log-in form should be displayed

  Scenario: a guest Customer cannot add a rental product to the favourite list
    When he opens the category "Rentals" from the navigation bar
    And he opens the rental product "Excavator"
    And he tries to add the product to the Favourite List
    Then the favourite error message "Unauthorized, can not add product to your favorite list." should be displayed
