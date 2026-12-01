package com.practicesoftwaretesting.bdd.steps;

import com.practicesoftwaretesting.bdd.ScenarioContext;
import com.practicesoftwaretesting.components.FieldErrors;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Validation steps shared by every form. "field" is the form field key, e.g. email -> email-error. */
public class CommonSteps {

    private final ScenarioContext ctx;

    public CommonSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    private FieldErrors errors() {
        return new FieldErrors(ctx.page());
    }

    @Then("I should see the {string} error {string}")
    public void shouldSeeError(String field, String message) {
        assertThat(errors().of(field)).hasText(message);
    }

    @Then("I should not see the {string} error")
    public void shouldNotSeeError(String field) {
        assertThat(errors().of(field)).isHidden();
    }

    @Then("I should see the following errors:")
    public void shouldSeeErrors(DataTable table) {
        for (var row : table.asMaps()) {
            assertThat(errors().of(row.get("field"))).hasText(row.get("message"));
        }
    }
}
