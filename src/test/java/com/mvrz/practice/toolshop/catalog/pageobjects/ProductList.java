package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mvrz.practice.toolshop.domain.ProductSummary;
import org.assertj.core.api.Assertions;
import org.junit.Assert;

import java.util.List;
import java.util.Objects;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ProductList {
    private final Page page;

    public ProductList(Page page) {
        this.page = page;
    }

    public void selectProductFromList(String productName) {
        page.waitForResponse(response -> response.url().contains("/related")
        && response.request().method().equals("GET")
        && response.status() == 200, () -> {
            page.locator(".card-title").getByText(productName,
                    new Locator.GetByTextOptions().setExact(true)).click();
        });
    }

    public List<String> getProductNames() {
        return page.getByTestId("product-name").allInnerTexts();
    }

    public String getSearchMessageCompletedMessage() {
        return page.getByTestId("no-results").textContent();
    }

    public List<ProductSummary> getProductSummaries() {
        return page.locator(".card").all()
                .stream()
                .map(productCard -> {
                    String productName = Objects.requireNonNull(productCard.getByTestId("product-name").textContent()).strip();
                    String productPrice = productCard.getByTestId("product-price").textContent();
                    return new ProductSummary(productName, productPrice, null);
                }).toList();

    }

    public void checkNameOccurrence(String name) {
        List<String> productNames = getProductNames();
            Assertions.assertThat(productNames).contains(name);
    }

    public void checkActivePage(String expectedActivePage) {
        page.waitForResponse(response -> response.url().endsWith("/products")
        && Objects.equals(response.request().method(), "QUERY")
        && response.status() == 200, () -> {
            assertThat(page.locator(".page-item.active .page-link"))
                    .hasText(expectedActivePage);
        });
    }
}
