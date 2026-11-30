package bdd.steps;

import bdd.support.TestContext;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.RequestOptions;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginSteps {

    private static final String LOGIN_URL = "https://practicesoftwaretesting.com/auth/login";
    private static final String REGISTER_API = "https://api.practicesoftwaretesting.com/users/register";

    private final TestContext ctx;

    // Set by "I am a registered customer"
    private String userEmail;
    private String userPassword;
    private String userFullName;

    public LoginSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private Page page() {
        return ctx.page();
    }

    private Locator passwordField() {
        return page().getByTestId("password");
    }

    @Given("I am on the login page")
    public void openLoginPage() {
        page().navigate(LOGIN_URL);
    }

    @Given("I am a registered customer")
    public void registerCustomer() {
        userEmail = "login.test." + UUID.randomUUID() + "@example.com";
        userPassword = "Pw-Test-8472!xQ";
        userFullName = "Test User";

        APIRequestContext api = ctx.newApiContext();
        try {
            APIResponse response = api.post(REGISTER_API, RequestOptions.create().setData(Map.of(
                    "first_name", "Test",
                    "last_name", "User",
                    "address", Map.of(
                            "street", "Main St 1",
                            "city", "Rome",
                            "state", "Lazio",
                            "country", "IT",
                            "postal_code", "00100"),
                    "phone", "0612345678",
                    "dob", "1990-01-01",
                    "email", userEmail,
                    "password", userPassword)));
            assertTrue(response.ok(),
                    "User registration failed: " + response.status() + " " + response.text());
        } finally {
            api.dispose();
        }
    }

    @When("I submit the login form")
    public void submit() {
        page().getByTestId("login-submit").click();
    }

    @When("I log in with email {string} and password {string}")
    public void logIn(String email, String password) {
        page().getByTestId("email").fill(email);
        passwordField().fill(password);
        submit();
    }

    @When("I log in with my credentials")
    public void logInWithMyCredentials() {
        logIn(userEmail, userPassword);
    }

    @When("I toggle the password visibility")
    public void togglePasswordVisibility() {
        page().locator("app-password-input button").click();
    }

    @Then("the password should be hidden")
    public void passwordHidden() {
        assertThat(passwordField()).hasAttribute("type", "password");
    }

    @Then("the password should be visible")
    public void passwordVisible() {
        assertThat(passwordField()).hasAttribute("type", "text");
    }

    @Then("I should still be on the login page")
    public void stillOnLoginPage() {
        assertThat(page()).hasURL(LOGIN_URL);
    }

    @Then("I should be on my account page")
    public void onAccountPage() {
        assertThat(page()).hasURL(Pattern.compile(".*/account$"));
        assertThat(page().getByTestId("page-title")).hasText("My account");
    }

    @Then("I should see my name in the navigation menu")
    public void nameInNavigationMenu() {
        assertThat(page().getByTestId("nav-menu")).containsText(userFullName);
    }
}
