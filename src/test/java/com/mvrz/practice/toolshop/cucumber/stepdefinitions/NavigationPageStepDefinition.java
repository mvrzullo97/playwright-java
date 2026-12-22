package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.NavigationBar;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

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

    @When("he opens the category {string} from the navigation bar")
    public void heOpensTheCategoryFromTheNavigationBar(String categoryName) {
        navigationBar.goToCategory(categoryName);
    }

    @When("he opens the URL {string}")
    public void heOpensTheURL(String endUrl) {
        navigationBar.openAccountPageFromURL(endUrl);
    }

    @Then("the page URL should end with {string}")
    public void thePageURLShouldEndWith(String relativePath) {
       navigationBar.checkRelativePath(relativePath);
    }

    @And("he reloads the page")
    public void heReloadsThePage() {
        navigationBar.reloadPage();
    }

    @When("he selects the language {string}")
    public void heSelectsTheLanguage(String language) {
        navigationBar.selectLanguage(language);
    }

    @Then("the navigation bar should show {string}, {string} and {string}")
    public void theNavigationBarShouldShowAnd(String home, String contact, String signIn) {
        navigationBar.checkTranslation(home, contact, signIn);
    }

    @When("he opens the Privacy Policy from the footer")
    public void heOpensThePrivacyPolicyFromTheFooter() {
        navigationBar.openPrivacyPolicy();
    }

    @When("he goes to the Forgot Password Page")
    public void heGoesToTheForgotPasswordPage() {
        navigationBar.openForgotPasswordPage();
    }
}
