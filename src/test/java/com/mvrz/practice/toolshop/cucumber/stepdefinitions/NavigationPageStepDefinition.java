package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.mvrz.practice.toolshop.catalog.pageobjects.NavigationBar;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;

public class NavigationPageStepDefinition {
    NavigationBar navigationBar;

    @Before
    public void setupPageObjects() {
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
    }

    @Given("a Customer is on the Home Page")
    public void aCustomerIsOnTheHomePage() {
        navigationBar.openHomePage();
    }

    @And("he goes to Login Page")
    public void heGoesToLoginPage() {
        navigationBar.goToLogInPage();
    }

    @And("he goes to Home Page")
    public void heGoesToHomePage() {
        navigationBar.goToHomePage();
    }

    @And("he goes to Contact Page")
    public void heGoesToContactPage() {
        navigationBar.goToContactPage();
    }

    @And("he goes to Cart Page")
    public void heGoesToCartPage() {
        navigationBar.goToCart();
    }

    @And("he goes to Account Page")
    public void heGoesToProfilePage() {navigationBar.goToAccountPage();}

}
