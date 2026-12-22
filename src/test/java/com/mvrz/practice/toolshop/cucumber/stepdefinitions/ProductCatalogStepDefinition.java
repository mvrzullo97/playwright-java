package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.NavigationBar;
import com.mvrz.practice.toolshop.catalog.pageobjects.ProductList;
import com.mvrz.practice.toolshop.catalog.pageobjects.SearchComponent;
import com.mvrz.practice.toolshop.domain.ProductSpecifications;
import com.mvrz.practice.toolshop.domain.ProductSummary;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.DataTableType;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.Assertions;
import java.util.List;
import java.util.Map;

public class ProductCatalogStepDefinition {

    NavigationBar navigationBar;
    SearchComponent searchComponent;
    ProductList productList;

    @Before
    public void setupPageObjects() {
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
        searchComponent = new SearchComponent(PlaywrightCucumberFixtures.getPage());
        productList = new ProductList(PlaywrightCucumberFixtures.getPage());
    }

    @DataTableType
    public ProductSummary productSummaryRow(Map<String, String> productData) {
        return new ProductSummary(productData.get("Product"), productData.get("Price"), productData.get("Brand"), productData.get("Availability") );
    }

    @DataTableType
    public ProductSpecifications productSpecificationsSummaryRow(Map<String, String> specificationsProduct) {
        return new ProductSpecifications(specificationsProduct.get("specification"), specificationsProduct.get("value"));
    }

    @When("he searches for {string}")
    public void heSearchesFor(String searchTerm) {
        searchComponent.searchBy(searchTerm);
    }

    @Then("the {string} product should be displayed")
    public void theProductShouldBeDisplayed(String productName) {
        List<String> matchingResults = productList.getProductNames();
        Assertions.assertThat(matchingResults).contains(productName);
    }

    @Then("the following products should be displayed:")
    public void theFollowingProductsShouldBeDisplayed(List<ProductSummary> expectedProductSummaries) {
        List<ProductSummary> matchingResults = productList.getProductSummaries();
        Assertions.assertThat(matchingResults).containsExactlyElementsOf(expectedProductSummaries);
        }

    @Then("no product should be displayed")
    public void noProductShouldBeDisplayed() {
        List<String> matchingResults = productList.getProductNames();
        Assertions.assertThat(matchingResults).isEmpty();
    }

    @And("the message {string} should be displayed")
    public void theMessageShouldBeDisplayed(String messageProductNotFound) {
        String messageRetrieved = productList.getSearchMessageCompletedMessage();
        Assertions.assertThat(messageRetrieved).isEqualTo(messageProductNotFound);
    }

    @And("he filters by {string}")
    public void heFiltersBy(String filterName) {
        searchComponent.filterBy(filterName);
    }

    @When("he sorts by {string}")
    public void heSortsBy(String sortFilter) {
        searchComponent.sortBy(sortFilter);
    }

    @Then("the first product displayed should be {string}")
    public void theFirstProductDisplayedShouldBeFirstProduct(String firstProductName) {
        List<String> matchingResults = productList.getProductNames();
        Assertions.assertThat(matchingResults).startsWith(firstProductName);
    }

    @And("he clears the research")
    public void heClearsTheResearch() {
        searchComponent.clearSearch();
    }

    @Then("the number of product displayed should be {int}")
    public void theNumberOfProductDisplayedShouldBe(int expectedNumberOfElements) {
        List<String> matchingResults = productList.getProductNames();
        org.junit.jupiter.api.Assertions.assertEquals(expectedNumberOfElements, matchingResults.size());
    }

    @When("he switches to page {string}")
    public void heSwitchesToPage(String pageNumber) {
        searchComponent.switchPageOfCatalog(pageNumber);
    }

    @When("he selects the price range from {int} to {int}")
    public void heSelectsThePriceRangeFromTo(int lowerBound, int upperBound) {
        searchComponent.selectPriceRange(lowerBound, upperBound);
    }

    @Then("only the products that respect the range should be displayed")
    public void onlyTheProductsThatRespectTheRangeShouldBeDisplayed(List<String> products) {
        Assertions.assertThat(productList.getProductNames()).isEqualTo((products));
    }

    @When("he filters by brand {string}")
    public void heFiltersByBrand(String brandName) {
        searchComponent.filterByBrand(brandName);
    }

    @Then("the products displayed should be:")
    public void theProductsDisplayedShouldBe(List<String> expectedProducts) {
        List<String> matchingResults = productList.getProductNames();
        Assertions.assertThat(matchingResults).isEqualTo(expectedProducts);
    }

    @Then("the following sub-categories should be selected:")
    public void theFollowingSubCategoriesShouldBeSelected(List<String> subCategories) {
        searchComponent.checkSelectedOptions(subCategories);
    }

    @When("he filters by category {string}")
    public void heFiltersByCategory(String categoryName) {searchComponent.filterByCategory(categoryName);}

    @When("he enables the eco-friendly filter")
    public void heEnablesTheEcoFriendlyFilter() {
        searchComponent.filterByEcoFriendly();
    }

    @Then("every product displayed should contain {string} in its name")
    public void everyProductDisplayedShouldContainInItsName(String name) {
        productList.checkNameOccurrence(name);
    }

    @Then("the page {string} should be the active page")
    public void thePageShouldBeTheActivePage(String expectedActivePage) {
        productList.checkActivePage(expectedActivePage);
    }
}
