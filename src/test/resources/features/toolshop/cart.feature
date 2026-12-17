Feature: Shopping Cart
  As a Customer,
  I want to review and change the products in my cart
  So that I pay only for what I need.

  Background:
    Given a Customer is on the Home Page

  Scenario: the cart shows the line price and the total of a product
    When he selects "Bolt Cutters"
    And he adds product to the cart
    And he goes to Cart Page
    Then the cart line price of "Bolt Cutters" should be "$48.41"
    And the cart total should be "$48.41"

  Scenario: changing the quantity in the cart updates the line price and the total
    When he selects "Bolt Cutters"
    And he adds product to the cart
    And he goes to Cart Page
    And he changes the cart quantity of "Bolt Cutters" to "3"
    Then the cart alert message "Product quantity updated." should be displayed
    And the cart line price of "Bolt Cutters" should be "$145.23"
    And the cart total should be "$145.23"
    And the cart icon should be displayed with quantity of 3

  Scenario: the cart total is the sum of all its products
    When he selects "Bolt Cutters"
    And he adds product to the cart
    And he goes to Home Page
    And he selects "Hammer"
    And he adds product to the cart
    And he goes to Cart Page
    Then the cart total should be "$60.99"

  Scenario: deleting the only product empties the cart
    When he selects "Bolt Cutters"
    And he adds product to the cart
    And he goes to Cart Page
    And he deletes the product form the cart
    Then the cart alert message "Product deleted." should be displayed
    And the cart empty message "The cart is empty. Nothing to display." should be displayed
    And the cart icon should not be visible
