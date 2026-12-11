package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.assertj.core.api.Assertions;

import java.util.List;
import java.util.Objects;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class SearchComponent {
    Page page;

    public SearchComponent(Page page) {
        this.page = page;
    }

    public void switchPageOfCatalog(String pageNumber) {
        page.locator(".page-item")
                .getByText(pageNumber)
                .click();
    }

    public void searchBy(String keyword) {

        var searchBar = page.getByPlaceholder("Search");
        var searchBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search"));

        page.waitForResponse(
                response -> response.url().endsWith("/products/search")
                        && response.request().postData() != null
                        && response.request().postData().contains("\"" + keyword + "\""),
                () -> {
                    searchBar.fill(keyword);
                    searchBtn.click();
                });
    }

    public void clearSearch() {
        page.waitForResponse(
                response -> response.url().endsWith("/products")
                        && response.request().postData() != null,
                        //&& Objects.requireNonNull(response.request().postData()).contains("is_rental"),
                () -> {
                    page.getByTestId("search-reset").click();
                });
    }

    public void filterBy(String filterName) {
        page.waitForResponse(
                response -> response.url().endsWith("/products")
                        && response.request().postData() != null
                        && Objects.requireNonNull(response.request().postData()).contains("by_category"),
                () -> {
                    page.getByLabel(filterName).click();
                });
    }

    public void sortBy(String sortFilter) {
        page.waitForResponse(
                response -> response.url().endsWith("/products")
                        && response.request().postData() != null
                        && Objects.requireNonNull(response.request().postData()).contains("sort"),
                () -> {
                    page.getByTestId("sort").selectOption(sortFilter);
                });
    }

    public void selectPriceRange(int lowerBound, int upperBound) {

        int actualLowerBound = 1;
        int actualUpperBound = 100;
        String direction="";
        int offsetUpper = upperBound-actualUpperBound;
        int offsetLower = lowerBound-actualLowerBound;

        direction = offsetUpper > 0 ? "ArrowRight" : "ArrowLeft";
        for (int i=1; i <= offsetUpper; i++) {
            page.getByRole(AriaRole.SLIDER,
                    new Page.GetByRoleOptions().setName("ngx-slider-max")
                            .setExact(true)).press(direction);
        }
        for (int i=1; i <= offsetLower; i++) {
            page.getByRole(AriaRole.SLIDER,
                    new Page.GetByRoleOptions().setName("ngx-slider")
                            .setExact(true)).press("ArrowRight");
        }
    }

    public void filterByBrand(String brandName) {
            Locator checkbox = page.locator("label")
                    .filter(new Locator.FilterOptions().setHasText(brandName))
                    .locator(".icheck");

            String brandId = checkbox.getAttribute("value");

            page.waitForResponse(
                    response -> response.url().endsWith("/products")
                            && response.request().method().equals("QUERY")
                            && response.status() == 200
                            && response.request().postData() != null
                            && Objects.requireNonNull(response.request().postData()).contains("\"by_brand\":\"" + brandId),
                    checkbox::check
            );
        }

    public void filterByCategory(String categoryName) {
        Locator checkbox = page.locator("label")
                .filter(new Locator.FilterOptions().setHasText(categoryName))
                .locator(".icheck");

        page.waitForResponse(
                response -> response.url().endsWith("/products")
                        && response.request().method().equals("QUERY")
                        && response.status() == 200
                        && response.request().postData() != null
                        && Objects.requireNonNull(response.request().postData()).contains("\"by_category\":\""), checkbox::check
        );
    }

    public void checkSelectedOptions(List<String> subcategories) {
            for (String subCategory : subcategories) {
                assertThat(page.getByLabel(subCategory, new Page.GetByLabelOptions().setExact(true))).isChecked();
            }
    }

    public void filterByEcoFriendly() {
        page.waitForResponse(
                response -> response.url().endsWith("/products")
                        && response.request().method().equals("QUERY")
                        && response.status() == 200
                        && response.request().postData() != null
                        && Objects.requireNonNull(response.request().postData()).contains("\"eco_friendly\":\""), () -> {
                    page.getByLabel(" Show only eco-friendly products").check();
        });
    }
}

