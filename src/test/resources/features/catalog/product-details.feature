Feature: Product Details
  As a Customer,
  I want see the product details, check its quantity
  and verify the possibility to add it in a cart

  Background:
    Given a Customer is on the Home Page

  Scenario: search for Pliers and click on a product to see its details
    When he searches for "pliers"
    And he selects "Combination Pliers"
    Then the product details of "Combination Pliers" should be displayed

  Scenario: search for an out-of-stock product and try to add it to the a cart
    When he searches for "pliers"
    And he selects "Long Nose Pliers"
    Then the product should not be able to added to the cart

  Scenario: select a product and check the active co2 rate
    When he switches to page "3"
    And he selects "Measuring Tape"
    Then the co2 active rate should be "C"

  Scenario: increase the quantity of a product and add them to the cart
    When he selects "Bolt Cutters"
    And he increases the product quantity of 3
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 3

  Scenario: add a product to the favourite list
    And a new random customer registers your account and logs in
    And he goes to Home Page
    When he searches for "pliers"
    And he selects "Combination Pliers"
    And add the product to the Favourite List
    Then the "Combination Pliers" product should be displayed in the List

  Scenario: remove a product from the cart
    And he selects "Combination Pliers"
    And he adds product to the cart
    And he goes to Cart Page
    When he deletes the product form the cart
    Then the product "Combination Pliers" should not be displayed into the cart

  Scenario: check the unit price of a product
    When he searches for "pliers"
    And he selects "Combination Pliers"
    Then the unit price should be "14.15"

  Scenario: check the specifications of a product
    When he searches for "pliers"
    And he selects "Combination Pliers"
    Then the product specifications should be:
      | specification   | value                 |
      | Handle Material | Bi-component          |
      | Length          | 200mm                 |
      | Material        | Chrome Vanadium Steel |
      | Warranty        | 2years                |
      | Weight          | 340g                  |

  Scenario: the product quantity cannot be decreased below 1
    When he selects "Combination Pliers"
    And he decreases the product quantity of 1
    Then the product quantity should be 1

  Scenario: increase and then decrease the quantity before adding to the cart
    When he selects "Bolt Cutters"
    And he increases the product quantity of 4
    And he decreases the product quantity of 2
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 2

  Scenario: add the same product to the cart twice
    When he selects "Combination Pliers"
    And he adds product to the cart
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 2

  Scenario: a guest Customer cannot add a product to the favourite list
    When he searches for "pliers"
    And he selects "Combination Pliers"
    And he tries to add the product to the Favourite List
    Then the favourite error message "Unauthorized, can not add product to your favorite list." should be displayed

  Scenario: the related products section should show other products of the same category
    When he selects "Pliers"
    Then the related products should be:
      | Combination Pliers |
      | Bolt Cutters       |
      | Long Nose Pliers   |
      | Slip Joint Pliers  |
    And the related products should not contain "Pliers"

  Scenario: open a related product from the product details
    When he selects "Pliers"
    And he opens the related product "Combination Pliers"
    Then the product details of "Combination Pliers" should be displayed

  Scenario Outline: an invalid quantity typed by hand should be reset to 1
    When he selects "Pliers"
    And he types "<Quantity>" as product quantity
    Then the product quantity should be 1
    Examples:
      | Quantity |
      | 0        |
      | -3       |

  Scenario: a product added with an invalid typed quantity should be added only once
    When he selects "Pliers"
    And he types "0" as product quantity
    And he adds product to the cart
    Then the cart icon should be displayed with quantity of 1