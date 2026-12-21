Feature: Product Catalog
  As a Customer,
  I want search, filter and sort products in the catalog
  So that I can find I need quickly.
  Alessio is an on-line Customer

  Background:
    Given a Customer is on the Home Page

  Rule: Customers should be able to search for products By Name
    Example: The one where Alessio searches for a Pliers
      When he searches for "Pliers"
      Then the "Pliers" product should be displayed

    Example: The one where Alessio searches for a general product
      When he searches for "saw"
      Then the following products should be displayed:
        | Product      | Price  |
        | Wood Saw     | $12.18 |
        | Circular Saw | $80.19 |

    Example: The one where Alessio searches in capital letters
      When he searches for "PLIERS"
      Then the products displayed should be:
        | Combination Pliers |
        | Pliers             |
        | Long Nose Pliers   |
        | Slip Joint Pliers  |

    Example: The one where Alessio types spaces around the keyword
      When he searches for "  pliers  "
      Then the products displayed should be:
        | Combination Pliers |
        | Pliers             |
        | Long Nose Pliers   |
        | Slip Joint Pliers  |

    Example: The one where Alessio searches for a product that doesn't exist
      When he searches for "Product-does-not-exist"
      Then no product should be displayed
      And the message "There are no products found." should be displayed

  Rule: Customer should be able to narrow downs their search by category
    Example: The one where Alessio only wants to see Hand Saw
      When he filters by "Hand Saw"
      Then the "Wood Saw" product should be displayed

  Rule: Customer should be able to sort products by various criteria
    Scenario Outline: Alessio sorts by different criteria
      When he sorts by "<Sort>"
      Then the first product displayed should be "<First Product>"
      Examples:
        | Sort | First Product |
        | Name (A - Z) | Adjustable Wrench |
        | Name (Z - A) | Wood Saw          |
        | Price (High - Low) | Drawer Tool Cabinet |
        | Price (Low - High) | Washers             |
        | CO₂ Rating (A - E) | Wood Saw            |
        | CO₂ Rating (E - A) | Cordless Drill 12V  |

  Rule: Customer should be able to clear the research
    Example: The one where Alessio searches for a wrench and then he clears the research
      When he searches for "wrench"
      And he clears the research
      Then the number of product displayed should be 9

  Rule: Customer should be able to select the price range
    Scenario: select the price range
      When he selects the price range from 100 to 180
      Then only the products that respect the range should be displayed
        |Random Orbit Sander   |
        |Cordless Drill 18V    |
        |Cordless Drill 20V    |
        |Wooden Workbench      |
        |Workbench with Drawers|

  Rule: Customer should be able to filter by brand
    Example: The one where Alessio only wants MightyCraft Hardware products
      When he filters by brand "MightyCraft Hardware"
      Then the products displayed should be:
        | Claw Hammer        |
        | Bolt Cutters       |
        | Long Nose Pliers   |
        | Slip Joint Pliers  |
        | Chisels Set        |
        | Belt Sander        |
        | Cordless Drill 12V |
        | Drawer Tool Cabinet|
        | Screws             |

    Example: The one where Alessio combines a category and a brand
      When he filters by "Hammer"
      And he filters by brand "MightyCraft Hardware"
      Then the products displayed should be:
        | Claw Hammer |

  Rule: Selecting a parent category should select all its sub-categories
    Example: The one where Alessio selects Power Tools
      When he filters by category "Power Tools"
      Then the following sub-categories should be selected:
        | Grinder |
        | Sander  |
        | Saw     |
        | Drill   |
      And the products displayed should be:
        | Sheet Sander       |
        | Belt Sander        |
        | Circular Saw       |
        | Cordless Drill 24V |
        | Cordless Drill 12V |

  Rule: Customer should be able to see only eco-friendly products
    Example: The one where Alessio enables the eco-friendly filter
      When he enables the eco-friendly filter
      Then the products displayed should be:
        | Wood Saw                     |
        | Safety Goggles               |
        | Safety Helmet Face Shield    |
        | Protective Gloves            |
        | Super-thin Protection Gloves |
        | Construction Helmet          |
        | Ear Protection               |
        | Drawer Tool Cabinet          |
        | Tool Cabinet                 |

  Rule: Customer should be able to combine search and sort
    Example: The one where Alessio searches for hammers and sorts them by price
      When he searches for "hammer"
      And he sorts by "Price (Low - High)"
      Then every product displayed should contain "Hammer" in its name
      And the first product displayed should be "Thor Hammer"

  Rule: Customer should be able to navigate the catalog pages
    Example: The one where Alessio goes to the second page
      When he switches to page "2"
      Then the page "2" should be the active page
      And the first product displayed should be "Sledgehammer"

  Rule: Customer should be able to open a category from the navigation bar
    Scenario Outline: Alessio opens the "<Category>" category from the menu
      When he opens the category "<Category>" from the navigation bar
      Then the page URL should end with "<Path>"
      Examples:
        | Category      | Path                    |
        | Hand Tools    | /category/hand-tools    |
        | Power Tools   | /category/power-tools   |
        | Other         | /category/other         |
        | Special Tools | /category/special-tools |
        | Rentals       | /rentals                |
