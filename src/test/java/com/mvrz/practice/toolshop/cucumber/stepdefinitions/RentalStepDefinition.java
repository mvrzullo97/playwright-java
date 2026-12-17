package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.RentalProduct;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.assertj.core.api.Assertions;

import java.util.List;

public class RentalStepDefinition {

    RentalProduct rentalProduct;

    @Before
    public void setupPageObjects() {
        rentalProduct = new RentalProduct(PlaywrightCucumberFixtures.getPage());
    }


    @Then("the rental products should be:")
    public void theRentalProductsShouldBe(List<String> expectedRentalProducts) {
        List<String> rentalProductResults = rentalProduct.getRentalProducts();
        Assertions.assertThat(rentalProductResults).containsAnyElementsOf(expectedRentalProducts);
    }

    @And("he opens the rental product {string}")
    public void heOpensTheRental(String product) {
        rentalProduct.openRentalProduct(product);
    }

    @And("the rental duration slider should be displayed")
    public void theRentalDurationSliderShouldBeDisplayed() {
        org.junit.jupiter.api.Assertions.assertTrue(rentalProduct.checkRentalSlider());
    }

    @And("he sets the rental duration to {int} hours")
    public void heSetsTheRentalDurationToHours(int duration) {
        rentalProduct.setDuration(duration);
    }

    @Then("the cost per hours {string} should be displayed")
    public void theCostPerHoursShouldBeDisplayed(String expectedCostPerHour) {
        Assertions.assertThat(rentalProduct.getCostPerHour()).isEqualTo(expectedCostPerHour);
    }

    @Then("the total price {string} should be displayed")
    public void forRentalDurationTheTotalPriceShouldBeDisplayed(String expectedTotalPrice) {
        Assertions.assertThat(rentalProduct.getTotalPrice()).isEqualTo(expectedTotalPrice);
    }
}
