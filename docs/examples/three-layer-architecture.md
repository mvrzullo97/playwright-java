# Three-layer architecture: test → workflow → page/component

The example below is one vertical slice, "a guest adds a product to the cart". Dependencies only point downward.

## Domain model: records

```java
package com.practicesoftwaretesting.domain;

public record Product(String name, BigDecimal price) {}

public record Address(String street, String city, String state, String country, String postalCode) {
    public static Address sample() {
        return new Address("Via Roma 1", "Milano", "MI", "IT", "20100");
    }
}

public record Customer(String firstName, String lastName, String email, String password, Address address) {
    public static Customer random() {
        return new Customer("Test", "Customer", "test-" + UUID.randomUUID() + "@example.com",
                "Sup3r$ecret!" + UUID.randomUUID().toString().substring(0, 6), Address.sample());
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}
```

## Component objects: reusable UI pieces, scoped to a root

```java
package com.practicesoftwaretesting.components;

public class NavBar {
    private final Locator root;

    public NavBar(Page page) {
        this.root = page.getByRole(AriaRole.NAVIGATION);
    }

    public Locator cartQuantity() { return root.getByTestId("cart-quantity"); }
    public Locator userMenu()     { return root.getByTestId("nav-menu"); }

    public void openCart() {
        root.getByTestId("nav-cart").click();
    }
}

public class ProductCard {
    private final Locator root;

    public ProductCard(Locator root) {
        this.root = root;
    }

    public Product toProduct() {
        var name = root.getByRole(AriaRole.HEADING).innerText().strip();
        var price = root.getByTestId("product-price").innerText().replace("$", "").strip();
        return new Product(name, new BigDecimal(price));
    }

    public ProductPage open() {
        root.click();
        return new ProductPage(root.page());
    }
}
```

## Page objects: one page, its locators and actions, no assertions

```java
package com.practicesoftwaretesting.pages;

public class HomePage {
    private final Page page;

    public HomePage(Page page) {
        this.page = page;
    }

    public HomePage open() {
        page.navigate("/");
        return this;
    }

    public NavBar navBar() {
        return new NavBar(page);
    }

    public ProductCard productNamed(String name) {
        var heading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(name));
        return new ProductCard(page.getByRole(AriaRole.LINK).filter(new Locator.FilterOptions().setHas(heading)));
    }
}

public class ProductPage {
    private final Page page;

    public ProductPage(Page page) {
        this.page = page;
    }

    public ProductPage addToCart() {
        page.waitForResponse(
                r -> r.url().contains("/carts") && r.ok(),
                () -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to cart")).click());
        return this;
    }
}
```

## Workflow: a business action that composes pages, no locators, no assertions

```java
package com.practicesoftwaretesting.workflows;

public class CartWorkflow {
    private final Page page;

    public CartWorkflow(Page page) {
        this.page = page;
    }

    @Step("Add \"{0}\" to the cart")
    public Product addToCart(String productName) {
        var card = new HomePage(page).open().productNamed(productName);
        var product = card.toProduct();
        card.open().addToCart();
        return product;
    }
}
```

## Test: intent plus assertions only

```java
package com.practicesoftwaretesting.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;

@UsePlaywright(PlaywrightConfig.class)
class CartIT implements TakesFinalScreenshot {

    @Test
    void guestCanAddAProductToTheCart(Page page) {
        var added = new CartWorkflow(page).addToCart("Combination Pliers");

        assertThat(new NavBar(page).cartQuantity()).hasText("1");
        then(added.name()).isEqualTo("Combination Pliers");
    }
}
```

## Checklist when adding code

- Is there a locator in a test or step? Move it into a page or component.
- Does a page reach into another page's elements? Extract a component.
- Does a test chain more than ~3 page calls? Extract a workflow method.
- Is there an assertion inside a page or workflow? Return a `Locator`/record instead, and assert in the test.
