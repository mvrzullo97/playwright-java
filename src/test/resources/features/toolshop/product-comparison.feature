Feature: Product Comparison
  As a Customer,
  I want to compare products side by side
  So that I can choose the one that fits my needs.

  Background:
    Given a Customer is on the Home Page

  Scenario: the comparison bar shows how many products are selected
    When he adds "Combination Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    Then the comparison bar message "2 product(s) selected" should be displayed

  Scenario: compare two products side by side
    When he adds "Combination Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    And he opens the comparison
    Then the page URL should end with "/comparison"
    And the compared products should be:
      | Product            | Price  | Brand                |
      | Combination Pliers | $14.15 | ForgeFlex Tools      |
      | Bolt Cutters       | $48.41 | MightyCraft Hardware |

  Scenario: no more than four products can be compared
    When he adds "Combination Pliers" to the comparison
    And he adds "Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    And he adds "Long Nose Pliers" to the comparison
    And he adds "Slip Joint Pliers" to the comparison
    Then the comparison bar message "4 product(s) selected" should be displayed

  Scenario: the comparison is kept after reloading the page
    When he adds "Combination Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    And he reloads the page
    Then the comparison bar message "2 product(s) selected" should be displayed

  Scenario: the comparison shows the availability of each product
    When he adds "Combination Pliers" to the comparison
    And he adds "Long Nose Pliers" to the comparison
    And he opens the comparison
    Then the compared products should be:
      | Product            | Price  | Brand                |Availability|
      | Combination Pliers | $14.15 | ForgeFlex Tools      | In Stock   |
      | Long Nose Pliers| $14.24 | MightyCraft Hardware | Out of Stock|

  Scenario: remove a product from the comparison
    When he adds "Combination Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    And he opens the comparison
    And he removes "Bolt Cutters" from the comparison
    Then the compared products should be:
      | Product            | Price  | Brand           |
      | Combination Pliers | $14.15 | ForgeFlex Tools |

  Scenario: clear the whole comparison
    When he adds "Combination Pliers" to the comparison
    And he adds "Bolt Cutters" to the comparison
    And he opens the comparison
    And he clears the comparison
    Then the comparison empty message "No products selected for comparison. Add products from the overview page.Browse Products" should be displayed
