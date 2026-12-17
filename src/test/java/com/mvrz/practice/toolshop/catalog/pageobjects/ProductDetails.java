package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.mvrz.practice.toolshop.domain.ProductSpecifications;
import org.assertj.core.api.Assertions;

import java.util.List;
import java.util.Objects;

public class ProductDetails {
    private final Page page;

    public ProductDetails(Page page) {
        this.page = page;
    }

    public void increaseQuantity(int quantity) {
        var increaseQuantityBtn = page.getByTestId("increase-quantity");
        int i;
        for (i = 1; i < quantity; i++) {increaseQuantityBtn.click();}
    }

    public int getProductQuantityInTheCart() {
        return Integer.
                parseInt(Objects.requireNonNull(
                        page.getByTestId("cart-quantity").textContent())
                );
    }

    public void addProductInCart() {
        Locator addToCartButton = page.getByTestId("add-to-cart");
        Locator alert = page.getByRole(AriaRole.ALERT,
                new Page.GetByRoleOptions().setName("Product added to shopping cart."));

        addToCartButton.click();
        PlaywrightAssertions.assertThat(alert).isVisible();
        PlaywrightAssertions.assertThat(alert).isHidden(
                new LocatorAssertions.IsHiddenOptions().setTimeout(10_000));
    }

    public void addProductToFavouriteList() {
        page.getByTestId("add-to-favorites").click();
        PlaywrightAssertions.assertThat(page.getByRole(AriaRole.ALERT,
                new Page.GetByRoleOptions()
                        .setName(" Product added to your favorites list.")))
                .isVisible();
    }

    public String getProductName() {
        return Objects.requireNonNull(page.getByTestId("product-name")
                .textContent()).strip();
    }

    public void checkOutOfStockProduct() {
        PlaywrightAssertions.assertThat(page.getByTestId("add-to-cart")).isDisabled();
    }

    public String getCo2ActiveRate() {
        return page.locator(".co2-letter.active").textContent();
    }

    public boolean isCartIconVisible() {
        return page.getByTestId("cart-quantity").isVisible();
    }

    public void deleteProductFromTheCart() {
        page.waitForResponse(response -> response.url().contains("/carts")
                && response.status() == 200
                && response.request().method().equals("GET"),
                () -> {
                    page.locator(".btn-danger").click();
                });
        PlaywrightAssertions.assertThat(page.getByRole(AriaRole.ALERT,
                new Page.GetByRoleOptions().setName("Product deleted."))).isVisible();
        PlaywrightAssertions.assertThat(page.locator(".ng-star-inserted")
                .getByText("The cart is empty. Nothing to display."))
                .isVisible();
    }

    public boolean productIsPresentInTheCart(String productName) {
        return page.getByTestId("product-title").getByText(productName).isVisible();
    }

    public void checkProductPrice(String expectedPrice) {
        Assertions.assertThat(page.getByTestId("unit-price").textContent()).isEqualTo(expectedPrice);
    }

    public List<ProductSpecifications> getSpecifications() {
        page.getByTestId("product-specs").waitFor();
        return page.getByTestId("spec-row").all().stream()
                .map(row -> new ProductSpecifications(
                        Objects.requireNonNull(row.getByTestId("spec-name").textContent()).strip(),
                        Objects.requireNonNull(row.getByTestId("spec-value").textContent()).strip()))
                .toList();
    }

    public void checkSpecifications(List<ProductSpecifications> expectedSpecifications) {
        Assertions.assertThat(getSpecifications())
                .containsExactlyInAnyOrderElementsOf(expectedSpecifications);
    }

    public void decreaseQuantity(int quantity) {
        var decreaseQuantityBtn = page.getByTestId("decrease-quantity");
        for (int i = 0; i < quantity; i++) {decreaseQuantityBtn.click();}
    }

    public int getProductQuantity() {
        return Integer.parseInt(page.getByTestId("quantity").inputValue());
    }

    public void clickAddFavouriteList() {
        page.getByTestId("add-to-favorites").click();
    }

    public String getAlertMessage() {
        return Objects.requireNonNull(page.getByRole(AriaRole.ALERT).textContent()).strip();
    }

    public void compareProduct() {
        page.getByTestId("add-to-compare").click();
    }

    public String getComparisonMessage() {
        return (page.locator("[data-test='comparison-bar'] span:has(fa-icon)")).innerText().trim();
    }

    public void openComparison() {
        page.waitForResponse(response -> response.url().contains("/graphql")
                && response.status() == 200
                && response.request().method().equals("POST"), () -> {
            page.getByTestId("compare-link").click();
        });
    }

    public void openRelatedProduct(String productName) {
        page.locator("h5.card-title:text-is(\"" + productName + "\")").click();
        page.waitForResponse(response -> response.url().contains("/related")
        && response.request().method().equals("GET")
        && response.status() == 200, () -> {});
    }

    public void typeQuantity(String quantity) {
        page.getByTestId("quantity").fill(quantity);
    }
}
