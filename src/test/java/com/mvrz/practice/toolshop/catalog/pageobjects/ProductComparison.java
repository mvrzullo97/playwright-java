package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.mvrz.practice.toolshop.domain.ProductSummary;

import java.util.List;
import java.util.stream.IntStream;

public class ProductComparison {

    private final Page page;

    public ProductComparison(Page page) {
        this.page = page;
    }

    // The comparison table is transposed: each product is a column, each attribute a row.
    // Read each attribute row and zip the cells by column index.
    public List<ProductSummary> getProductInfoComparison() {
        Locator comparisonTable = page.getByTestId("comparison-table");
        comparisonTable.getByTestId("product-name").first().waitFor();

        List<String> names = comparisonTable.getByTestId("product-name").allTextContents();
        List<String> prices = comparisonTable.getByTestId("compare-price").allTextContents();
        List<String> brands = comparisonTable.getByTestId("compare-brand").allTextContents();

        return IntStream.range(0, names.size())
                .mapToObj(i -> new ProductSummary(
                        names.get(i).strip(),
                        prices.get(i).strip(),
                        brands.get(i).strip()))
                .toList();
    }

    public void removeProductFromComparison(String productName) {
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Remove " + productName + " from comparison").setExact(true)).click();
    }

    public void clearComparison() {
        page.getByTestId("clear-comparison").click();
    }

    public String getComparisonMessage() {
        return page.getByTestId("comparison-empty").textContent();
    }

    public List<String> getRelatedProducts() {
        return page.locator(".card-title").allInnerTexts();
    }
}

