package bdd.steps;

import bdd.support.TestContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.FilePayload;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ContactSteps {

    private static final String CONTACT_URL = "https://practicesoftwaretesting.com/contact";
    private static final String VALID_MESSAGE =
            "Hello, I would like more information about the availability of your tools.";
    private static final String THANK_YOU = "Thanks for your message! We will contact you shortly.";

    private final TestContext ctx;

    public ContactSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private Page page() {
        return ctx.page();
    }

    @Given("I am on the contact page")
    public void openContactPage() {
        page().navigate(CONTACT_URL);
    }

    @Given("I have filled in the contact form with valid data")
    public void fillValidForm() {
        page().getByTestId("first-name").fill("John");
        page().getByTestId("last-name").fill("Doe");
        page().getByTestId("email").fill("john.doe@example.com");
        page().getByTestId("subject").selectOption("customer-service");
        page().getByTestId("message").fill(VALID_MESSAGE);
    }

    @When("I enter a message of {int} characters")
    public void enterMessageOfLength(int length) {
        page().getByTestId("message").fill("a".repeat(length));
    }

    @When("I attach a text file {string} with content {string}")
    public void attachTextFile(String name, String content) {
        page().getByTestId("attachment").setInputFiles(
                new FilePayload(name, "text/plain", content.getBytes()));
    }

    @When("I attach an empty text file {string}")
    public void attachEmptyTextFile(String name) {
        page().getByTestId("attachment").setInputFiles(
                new FilePayload(name, "text/plain", new byte[0]));
    }

    @When("I submit the contact form")
    public void submit() {
        page().getByTestId("contact-submit").click();
    }

    @Then("I should see the following contact form errors:")
    public void shouldSeeErrors(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            assertThat(page().getByTestId(row.get("field") + "-error")).hasText(row.get("message"));
        }
    }

    @Then("the subject dropdown should offer the following options:")
    public void subjectDropdownOptions(List<String> expected) {
        assertThat(page().locator("[data-test=subject] option:not([disabled])"))
                .hasText(expected.toArray(String[]::new));
    }

    @Then("my message should be sent successfully")
    public void messageSentSuccessfully() {
        assertThat(page().getByText(THANK_YOU)).isVisible();
    }
}
