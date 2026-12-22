package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.*;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.Assertions;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckoutCartStepDefinition {

    NavigationBar navigationBar;
    SearchComponent searchComponent;
    ProductList productList;
    ProductDetails productDetails;
    CheckoutCart checkoutCart;

    @Before
    public void setupPageObjects() {
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
        searchComponent = new SearchComponent(PlaywrightCucumberFixtures.getPage());
        productList = new ProductList(PlaywrightCucumberFixtures.getPage());
        productDetails = new ProductDetails(PlaywrightCucumberFixtures.getPage());
        checkoutCart = new CheckoutCart(PlaywrightCucumberFixtures.getPage());
    }

    @Given("he selects {string} and adds it to the cart")
    public void selectProductAndAddToTheCart(String productName) {
        navigationBar.goToHomePage();
        searchComponent.searchBy(productName);
        productList.selectProductFromList(productName);
        productDetails.increaseQuantity(2);
        productDetails.addProductInCart();
        navigationBar.goToCart();
        Assertions.assertThat(checkoutCart.checkOutItem()).isEqualTo(productName);
        assertTrue(productDetails.isCartIconVisible());
    }

    @Given("a Customer added {string} to the cart and compiled guest form")
    public void addProductToTheCartAndCompileGuestForm(String productName) {
        navigationBar.openHomePage();
        selectProductAndAddToTheCart(productName);
        assertTrue(checkoutCart.checkCurrentPhase("Cart"));
        proceedToCheckout();
        assertTrue(checkoutCart.checkCurrentPhase("Sign in"));
        compileGuestForm();
        submitGuestForm();
        proceedToCheckout();
        assertTrue(checkoutCart.checkCurrentPhase("Billing Address"));
    }

    @When("he proceeds to checkout")
    public void proceedToCheckout() {
        checkoutCart.clickCheckOutButton();
    }

    @Then("the checkout phase message {string} should be displayed")
    public void loggedCustomerMessageShouldBeDisplayed(String actualMessage) {
        Assertions.assertThat(checkoutCart.getMessage()).contains(actualMessage);
    }

    @Then("a log-in form should be displayed")
    public void logInFormShouldBeDisplayed() {
        checkoutCart.checkLogInForm();
    }

    @And("he compiles the guest form")
    public void compileGuestForm() {
        checkoutCart.compileForm(
                "guestaccount@gmail.com",
                "Guest",
                "Account");
    }

    @And("he submits the guest form")
    public void submitGuestForm() {
        checkoutCart.submitForm();
    }

    @And("he deletes {string}")
    public void deleteField(String fieldName) {
        checkoutCart.clearFieldName(fieldName);
    }

    @Then("the alert message {string} for {string} should be displayed")
    public void alertMessageShouldBeDisplayed(String actualAlert, String fieldName) {
        Assertions.assertThat(checkoutCart.getAlertMessage(fieldName)).isEqualTo(actualAlert);
    }

    @When("he compiles the billing address form")
    public void compileBillingAddressForm() {
        checkoutCart.compileBillingForm(
                "Italy",
                "86170",
                "205");
    }

    @Then("the payment phase should be displayed")
    public void paymentPhaseShouldBeDisplayed() {
        assertTrue(checkoutCart.checkCurrentPhase("Payment"));
    }

    @And("he chooses the {string} payment method")
    public void choosePaymentMethod(String paymentMethod) {
        checkoutCart.compilePaymentMethod(paymentMethod);
    }

    @And("he confirms the payment")
    public void confirmPayment() {
        checkoutCart.clickOnConfirmButton();
    }

    @Then("the operation success message {string} should be displayed")
    public void theOperationSuccessMessageShouldBeDisplayed(String expectedMessage) {
        Assertions.assertThat(checkoutCart.getConfirmationMessage()).contains(expectedMessage);
    }

    @Then("the cart line price of {string} should be {string}")
    public void theCartLinePriceOfShouldBe(String productName, String productPrice) {
        checkoutCart.checkProductInfos(productName, productPrice);
    }

    @And("the cart total should be {string}")
    public void theCartTotalShouldBe(String expectedTotal) {
        Assertions.assertThat(checkoutCart.getCartTotal()).isEqualTo(expectedTotal);
    }

    @And("he changes the cart quantity of {string} to {string}")
    public void heChangesTheCartQuantityOfTo(String productName, String quantity) {
        checkoutCart.changeCartQuantity(productName, quantity);
    }

    @Then("the cart alert message {string} should be displayed")
    public void theCartAlertMessageShouldBeDisplayed(String expectedMessage) {
        Assertions.assertThat(checkoutCart.getAlertMessage(null)).contains(expectedMessage);
    }

    @And("the cart empty message {string} should be displayed")
    public void theCartEmptyMessageShouldBeDisplayed(String expectedMessage) {
        Assertions.assertThat(checkoutCart.getEmptyMessage()).contains(expectedMessage);
    }

    @Then("the cart subtotal should be {string}")
    public void theCartSubtotalShouldBe(String expectedSubtotal) {
        Assertions.assertThat(checkoutCart.getSubTotal()).isEqualTo(expectedSubtotal);
    }

    @And("the cart discount should be {string}")
    public void theCartDiscountShouldBe(String expectedDiscountPrice) {
        Assertions.assertThat(checkoutCart.getDiscountPrice()).isEqualTo(expectedDiscountPrice);
    }

    @And("he deletes {string} from the cart")
    public void heDeletesFromTheCart(String productName) {
        checkoutCart.deleteProduct(productName);
    }

    @Then("the cart discount should not be displayed")
    public void theCartDiscountShouldNotBeDisplayed() {
        org.junit.jupiter.api.Assertions.assertFalse(checkoutCart.isDiscount());
    }

    @And("he fills the credit card field {string} with {string}")
    public void heFillsTheCreditCardFieldWith(String fieldName, String value) {
        checkoutCart.compileCreditCardForm(fieldName, value);
    }

    @Then("the payment error {string} should be displayed")
    public void thePaymentErrorShouldBeDisplayed(String expectedErrorMessage) {
        Assertions.assertThat(checkoutCart.getPaymentErrorMessage()).contains(expectedErrorMessage);
    }

    @And("he completes an order for {string} paying with {string}")
    public void heCompletesAnOrderForPayingWith(String productName, String paymentMethod) {
        navigationBar.openHomePage();
        searchComponent.searchBy(productName);
        productList.selectProductFromList(productName);
        productDetails.addProductInCart();
        navigationBar.goToCart();
        proceedToCheckout();
        proceedToCheckout();
        checkoutCart.compileBillingForm("Italy", "86170", "205");
        proceedToCheckout();
        checkoutCart.selectPaymentMethod(paymentMethod);
        checkoutCart.submitPaymentForm();
        checkoutCart.clickOnConfirmButton();
    }
}
