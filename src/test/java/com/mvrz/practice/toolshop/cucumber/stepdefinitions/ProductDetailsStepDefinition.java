package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.*;
import com.mvrz.practice.toolshop.domain.ProductSpecifications;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductDetailsStepDefinition {
    SearchComponent searchComponent;
    ProductList productList;
    ProductDetails productDetails;
    FavouriteList favouriteList;
    NavigationBar navigationBar;
    ProductComparison productComparison;
    RentalProduct rentalProduct;

    @Before
    public void setupPageObjects() {
        searchComponent = new SearchComponent(PlaywrightCucumberFixtures.getPage());
        productList = new ProductList(PlaywrightCucumberFixtures.getPage());
        productDetails = new ProductDetails(PlaywrightCucumberFixtures.getPage());
        favouriteList = new FavouriteList(PlaywrightCucumberFixtures.getPage());
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
        productDetails = new ProductDetails(PlaywrightCucumberFixtures.getPage());
        rentalProduct = new RentalProduct(PlaywrightCucumberFixtures.getPage());
        productComparison = new ProductComparison(PlaywrightCucumberFixtures.getPage());
    }

    @And("he selects {string}")
    public void heSelects(String productName) {
        productList.selectProductFromList(productName);
    }

    @Then("the product details of {string} should be displayed")
    public void theProductDetailsOfShouldBeDisplayed(String expectedProductName) {
        String actualProductName = productDetails.getProductName();
        Assertions.assertEquals(actualProductName, expectedProductName);
    }

    @Then("the product should not be able to added to the cart")
    public void theProductShouldNotBeAbleToAddedToTheCart() {
        productDetails.checkOutOfStockProduct();
    }

    @Then("the co2 active rate should be {string}")
    public void theCoActiveRateShouldBe(String expectedCo2Rate) {
        String actualCo2ActiveRate = productDetails.getCo2ActiveRate();
        Assertions.assertEquals(actualCo2ActiveRate, expectedCo2Rate);
    }

    @And("he increases the product quantity of {int}")
    public void heIncreasesTheProductQuantityOf(int quantity) {
        productDetails.increaseQuantity(quantity);
    }

    @And("he adds product to the cart")
    public void addsProductToTheCart() {
        productDetails.addProductInCart();
    }

    @Then("the cart icon should be displayed with quantity of {int}")
    public void theCartIconShouldBeDisplayedWithQuantityOf(int expectedQuantity) {
        Assertions.assertEquals(
                productDetails.getProductQuantityInTheCart(),
                expectedQuantity);
    }

    @And("add the product to the Favourite List")
    public void addProductToTheFavouriteList() {
        productDetails.addProductToFavouriteList();
    }

    @Then("the {string} product should be displayed in the List")
    public void theProductShouldBeDisplayedInTheList(String productName) {
        navigationBar.goToFavouriteList();
        favouriteList.checkProductInList(productName);
    }

    @And("the cart icon should not be visible")
    public void cartIconShouldNotBeVisible() {
        Assertions.assertFalse(productDetails.isCartIconVisible());
    }

    @When("he deletes the product form the cart")
    public void heDeletesTheProductFormTheCart() {
        productDetails.deleteProductFromTheCart();
    }

    @Then("the product {string} should not be displayed into the cart")
    public void theProductShouldNotBeDisplayedIntoTheCart(String productName) {
        Assertions.assertFalse(productDetails.productIsPresentInTheCart(productName));
    }

    @Then("the unit price should be {string}")
    public void theUnitPriceShouldBe(String expectedPrice) {
        productDetails.checkProductPrice(expectedPrice);
    }

    @Then("the product specifications should be:")
    public void theProductSpecificationsShouldBe(List<ProductSpecifications> expectedSpecifications) {
        productDetails.checkSpecifications(expectedSpecifications);
    }

    @And("he decreases the product quantity of {int}")
    public void heDecreasesTheProductQuantityOf(int quantity) {
        productDetails.decreaseQuantity(quantity);
    }

    @Then("the product quantity should be {int}")
    public void theProductQuantityShouldBe(int expectedQuantity) {
        assertThat(productDetails.getProductQuantity()).isEqualTo(expectedQuantity);
    }

    @And("he tries to add the product to the Favourite List")
    public void heTriesToAddTheProductToTheFavouriteList() {
        productDetails.clickAddFavouriteList();
    }

    @Then("the favourite error message {string} should be displayed")
    public void theFavouriteErrorMessageShouldBeDisplayed(String expectedErrorMessage) {
        String actualErrorMessage = productDetails.getAlertMessage();
        assertThat(actualErrorMessage).isEqualTo(expectedErrorMessage);
    }

    @When("he adds {string} to the comparison")
    public void heAddsToTheComparison(String productName) {
        navigationBar.goToHomePage();
        searchComponent.searchBy(productName);
        productList.selectProductFromList(productName);
        productDetails.compareProduct();
    }

    @Then("the comparison bar message {string} should be displayed")
    public void theComparisonBarMessageShouldBeDisplayed(String expectedMessage) {
        assertThat(productDetails.getComparisonMessage()).isEqualTo(expectedMessage);
    }

    @And("he opens the comparison")
    public void heOpensTheComparison() {
        productDetails.openComparison();
    }

    @And("he opens the related product {string}")
    public void heOpensTheRelatedProduct(String productName) {
        productDetails.openRelatedProduct(productName);
    }

    @Then("the related products should be:")
    public void theRelatedProductsShouldBe(List<String> expectedRelatedProducts) {
        List<String> relatedProducts = productComparison.getRelatedProducts();
        org.assertj.core.api.Assertions.assertThat(relatedProducts).containsAnyElementsOf(expectedRelatedProducts);
    }

    @And("the related products should not contain {string}")
    public void theRelatedProductsShouldNotContain(String productName) {
        List<String> relatedProducts = productComparison.getRelatedProducts();
        org.assertj.core.api.Assertions.assertThat(relatedProducts).doesNotContain(productName);
    }

    @And("he types {string} as product quantity")
    public void heTypesAsProductQuantity(String quantity) {
        productDetails.typeQuantity(quantity);
    }

    @Then("the alert warning message {string} should be displayed")
    public void theAlertWarningMessageShouldBeDisplayed(String expectedMessage) {
        assertThat(productDetails.getAlertMessage()).isEqualTo(expectedMessage);
    }

    @And("the product quantity selector should not be displayed")
    public void theProductQuantitySelectorShouldNotBeDisplayed() {
        org.junit.jupiter.api.Assertions.assertFalse(rentalProduct.getProductQuantitySelector());
    }
}
