package com.practicesoftwaretesting.bdd.steps;

import com.practicesoftwaretesting.api.UserApi;
import com.practicesoftwaretesting.bdd.ScenarioContext;
import com.practicesoftwaretesting.domain.Customer;
import com.practicesoftwaretesting.pages.AccountPage;
import com.practicesoftwaretesting.pages.LoginPage;
import com.practicesoftwaretesting.workflows.AuthWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginSteps {

    private final ScenarioContext ctx;
    private Customer customer;

    public LoginSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    private AuthWorkflow auth() {
        return new AuthWorkflow(ctx.page());
    }

    private LoginPage loginPage() {
        return new LoginPage(ctx.page());
    }

    @Given("I am on the login page")
    public void openLoginPage() {
        auth().openLoginPage();
    }

    // Never the shared demo accounts: other people's failed attempts can lock them
    @Given("I am a registered customer")
    public void registeredCustomer() {
        customer = new UserApi(ctx.api()).registerRandomCustomer();
    }

    @When("I submit the login form without credentials")
    public void submitEmpty() {
        auth().submitEmpty();
    }

    @When("I log in with email {string} and password {string}")
    public void logIn(String email, String password) {
        auth().login(email, password);
    }

    @When("I log in with my credentials")
    public void logInAsCustomer() {
        auth().loginAs(customer);
    }

    @When("I type the password {string}")
    public void typePassword(String password) {
        loginPage().password().fill(password);
    }

    @When("I toggle the password visibility")
    public void togglePasswordVisibility() {
        loginPage().password().toggleVisibility();
    }

    @Then("the password should be hidden")
    public void passwordHidden() {
        assertThat(loginPage().password().field()).hasAttribute("type", "password");
    }

    @Then("the password should be visible")
    public void passwordVisible() {
        assertThat(loginPage().password().field()).hasAttribute("type", "text");
    }

    @Then("I should still be on the login page")
    public void stillOnLoginPage() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*" + LoginPage.PATH + "$"));
    }

    @Then("I should be on my account page")
    public void onAccountPage() {
        assertThat(ctx.page()).hasURL(Pattern.compile(".*" + AccountPage.PATH + "$"));
        assertThat(new AccountPage(ctx.page()).title()).hasText("My account");
    }

    @Then("I should see my name in the navigation menu")
    public void nameInNavigationMenu() {
        assertThat(new AccountPage(ctx.page()).navBar().userMenu()).containsText(customer.fullName());
    }
}
