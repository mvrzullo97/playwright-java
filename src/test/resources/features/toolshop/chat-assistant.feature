Feature: Chat Assistant
  As a Customer,
  I want a chat assistant that guides me through the shop
  So that I can find, order and pay for products or ask for support without leaving the page.

  Background:
    Given a Customer is on the Home Page
    And he opens the chat assistant

  # ---------- Opening and closing ----------

  Scenario: the chat assistant greets the Customer with the main menu
    Then the chat message "Hi! How can I help you today?" should be displayed
    And the chat options should be:
      | Find a product        |
      | Order a product       |
      | Checkout              |
      | Create support ticket |

  Scenario: the chat assistant can be closed
    When he closes the chat assistant
    Then the chat assistant should not be displayed

  Scenario: the chat conversation is kept after opening a product from the chat
    When he chooses "Find a product" in the chat
    And he sends "pliers" in the chat
    And he opens "Combination Pliers" from the chat
    And he opens the chat assistant
    Then the chat message "Here are some products I found:" should be displayed

  Scenario: Back to menu shows the main menu again
    When he chooses "Find a product" in the chat
    And he chooses "Back to menu" in the chat
    Then the chat message "Hi! How can I help you today?" should be displayed
    And the chat options should be:
      | Find a product        |
      | Order a product       |
      | Checkout              |
      | Create support ticket |

  # ---------- Find a product ----------

  Scenario: find a product through the chat
    When he chooses "Find a product" in the chat
    Then the chat message "What product are you looking for?" should be displayed
    When he sends "pliers" in the chat
    Then the chat message "Here are some products I found:" should be displayed
    And the chat products should be:
      | Combination Pliers |
      | Pliers             |
      | Long Nose Pliers   |
      | Slip Joint Pliers  |

  Scenario: the chat finds no product for an unknown name
    When he chooses "Find a product" in the chat
    And he sends "spaceship" in the chat
    Then the chat message "No products found. Try a different search." should be displayed

  Scenario: a product found in the chat opens its details page
    When he chooses "Find a product" in the chat
    And he sends "pliers" in the chat
    And he opens "Combination Pliers" from the chat
    Then the product details of "Combination Pliers" should be displayed
    And the chat assistant should not be displayed

  # ---------- Order a product ----------

  Scenario: choosing a product to order asks for the quantity
    When he chooses "Order a product" in the chat
    Then the chat message "What product would you like to order? Type a product name to search." should be displayed
    When he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    Then the chat message "How many would you like to order?" should be displayed
    And the chat options should be:
      | 1            |
      | 2            |
      | 3            |
      | 5            |
      | 10           |
      | Other        |
      | Back to menu |

  Scenario Outline: the chat order summary shows the total for the chosen quantity
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "<Quantity>" in the chat
    Then the chat order summary should show "Hammer", quantity "<Quantity>" and total "<Total>"
    Examples:
      | Quantity | Total   |
      | 1        | $12.58  |
      | 3        | $37.74  |
      | 10       | $125.80 |

  Scenario: a product ordered through the chat is added to the cart
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "3" in the chat
    And he chooses "Yes, add to cart" in the chat
    Then the chat message "What would you like to do next?" should be displayed
    And the cart icon should be displayed with quantity of 3

  Scenario: the quantity can be changed from the order summary
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "3" in the chat
    And he chooses "Change quantity" in the chat
    And he chooses "5" in the chat
    Then the chat order summary should show "Hammer", quantity "5" and total "$62.90"

  Scenario: a custom quantity can be typed in the chat
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "Other" in the chat
    Then the chat message "Please enter the quantity you want:" should be displayed
    When he sends "7" in the chat
    Then the chat order summary should show "Hammer", quantity "7" and total "$88.06"

  Scenario Outline: the chat rejects an invalid custom quantity
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "Other" in the chat
    And he sends "<Quantity>" in the chat
    Then the chat message "Please enter a valid number (1 or more)." should be displayed
    Examples:
      | Quantity |
      | abc      |
      | 0        |

  Scenario: a quantity above 99 ordered through the chat is capped in the cart
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "Other" in the chat
    And he sends "150" in the chat
    And he chooses "Yes, add to cart" in the chat
    Then the cart icon should be displayed with quantity of 99

  # ---------- Checkout ----------

  Scenario: the chat checkout warns when the cart is empty
    When he chooses "Checkout" in the chat
    Then the chat message "Your cart is empty. Please add some products first." should be displayed

  Scenario: the chat checkout shows the cart total and asks how to continue
    When he chooses "Order a product" in the chat
    And he sends "hammer" in the chat
    And he opens "Hammer" from the chat
    And he chooses "2" in the chat
    And he chooses "Yes, add to cart" in the chat
    And he chooses "Go to checkout" in the chat
    Then the chat cart total should be "$25.16"
    And the chat options should be:
      | Sign in           |
      | Continue as guest |

  Scenario: the chat sign in rejects wrong credentials
    When he selects "Bolt Cutters" and adds it to the cart
    And he opens the chat assistant
    And he chooses "Checkout" in the chat
    And he chooses "Sign in" in the chat
    And he sends "customer@practicesoftwaretesting.com" in the chat
    And he sends "wrongpassword" in the chat
    Then the chat message "Invalid email or password. Please try again." should be displayed
    And the chat options should be:
      | Try again         |
      | Continue as guest |
      | Back to menu      |

  Scenario: the chat guest checkout rejects an invalid email
    When he selects "Bolt Cutters" and adds it to the cart
    And he opens the chat assistant
    And he chooses "Checkout" in the chat
    And he chooses "Continue as guest" in the chat
    And he sends "not-an-email" in the chat
    Then the chat message "Please enter a valid email address." should be displayed

  Scenario: the chat guest checkout asks to confirm the billing address
    When he selects "Bolt Cutters" and adds it to the cart
    And he opens the chat assistant
    And he chooses "Checkout" in the chat
    And he chooses "Continue as guest" in the chat
    And he sends 8 messages in the chat:
      | guest.tester@example.com |
      | Guest                    |
      | Tester                   |
      | Via Roma 205             |
      | Isernia                  |
      | Molise                   |
      | Italy                    |
      | 86170                    |
    Then the chat message "Is this address correct?" should be displayed
    And the chat billing address should be "Via Roma 205", "Isernia, Molise", "Italy 86170"

  Scenario: the chat guest checkout offers every payment method
    When he selects "Bolt Cutters" and adds it to the cart
    And he opens the chat assistant
    And he chooses "Checkout" in the chat
    And he chooses "Continue as guest" in the chat
    And he sends 8 messages in the chat:
      | guest.tester@example.com |
      | Guest                    |
      | Tester                   |
      | Via Roma 205             |
      | Isernia                  |
      | Molise                   |
      | Italy                    |
      | 86170                    |
    And he chooses "Confirm" in the chat
    Then the chat options should be:
      | Credit Card       |
      | Bank Transfer     |
      | Buy Now Pay Later |
      | Gift Card         |
      | Cash on Delivery  |
      | Back to menu      |

  # ---------- Support ticket ----------

  Scenario: a support ticket is created through the chat
    When he chooses "Create support ticket" in the chat
    And he sends 3 messages in the chat:
      | Guest                    |
      | Tester                   |
      | guest.tester@example.com |
    And he chooses "Warranty" in the chat
    And he sends "My hammer handle broke after two days of normal use, please help me with the warranty." in the chat
    And he chooses "Skip" in the chat
    Then the chat message "Your support ticket has been submitted successfully! We'll get back to you soon." should be displayed

  Scenario: the support ticket offers the subjects of the contact form
    When he chooses "Create support ticket" in the chat
    And he sends 3 messages in the chat:
      | Guest                    |
      | Tester                   |
      | guest.tester@example.com |
    Then the chat options should be:
      | Customer service   |
      | Webmaster          |
      | Return             |
      | Payments           |
      | Warranty           |
      | Status of my order |

  Scenario: the support ticket rejects an invalid email
    When he chooses "Create support ticket" in the chat
    And he sends 3 messages in the chat:
      | Guest       |
      | Tester      |
      | wrong-email |
    Then the chat message "Please enter a valid email address." should be displayed

  Scenario: the support ticket message must be at least 50 characters long
    When he chooses "Create support ticket" in the chat
    And he sends 3 messages in the chat:
      | Guest                    |
      | Tester                   |
      | guest.tester@example.com |
    And he chooses "Warranty" in the chat
    And he sends "short" in the chat
    Then the chat message "Your message must be at least 50 characters long." should be displayed
