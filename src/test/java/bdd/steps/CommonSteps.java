package bdd.steps;

import bdd.support.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Steps shared by all forms. Fields and errors are located by their data-test attribute:
 * field "email" -> [data-test=email], its error -> [data-test=email-error].
 */
public class CommonSteps {

    private final TestContext ctx;

    public CommonSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("I enter {string} in the {string} field")
    public void enterValueInField(String value, String field) {
        ctx.page().getByTestId(field).fill(value);
    }

    @Then("I should see the {string} error {string}")
    public void shouldSeeError(String field, String message) {
        assertThat(ctx.page().getByTestId(field + "-error")).hasText(message);
    }

    @Then("I should not see the {string} error")
    public void shouldNotSeeError(String field) {
        assertThat(ctx.page().getByTestId(field + "-error")).isHidden();
    }
}
