package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.ProductComparison;
import com.mvrz.practice.toolshop.domain.ProductSummary;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.assertj.core.api.Assertions;

import java.util.List;

public class ProductComparisonStepDefinition {
    ProductComparison productComparison;

    @Before
    public void setupPageObjects() {
        productComparison = new ProductComparison(PlaywrightCucumberFixtures.getPage());
    }

    @And("the compared products should be:")
    public void theComparedProductsShouldBe(List<ProductSummary> expectedProductSummaries) {
        List<ProductSummary> compareResults = productComparison.getProductInfoComparison();
        Assertions.assertThat(compareResults).containsExactlyElementsOf(expectedProductSummaries);
    }

    @And("he removes {string} from the comparison")
    public void heRemovesFromTheComparison(String productName) {
        productComparison.removeProductFromComparison(productName);
    }

    @And("he clears the comparison")
    public void heClearsTheComparison() {
        productComparison.clearComparison();
    }

    @Then("the comparison empty message {string} should be displayed")
    public void theComparisonEmptyMessageShouldBeDisplayed(String expectedMessage) {
        Assertions.assertThat(productComparison.getComparisonMessage()).isEqualTo(expectedMessage);
    }
}
