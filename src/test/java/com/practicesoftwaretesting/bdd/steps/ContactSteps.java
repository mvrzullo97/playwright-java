package com.practicesoftwaretesting.bdd.steps;

import com.practicesoftwaretesting.bdd.ScenarioContext;
import com.practicesoftwaretesting.domain.Attachment;
import com.practicesoftwaretesting.domain.ContactMessage;
import com.practicesoftwaretesting.pages.ContactPage;
import com.practicesoftwaretesting.workflows.ContactWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ContactSteps {

    private final ScenarioContext ctx;

    public ContactSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    private ContactWorkflow contact() {
        return new ContactWorkflow(ctx.page());
    }

    private ContactPage contactPage() {
        return new ContactPage(ctx.page());
    }

    @Given("I am on the contact page")
    public void openContactPage() {
        contact().openContactPage();
    }

    @When("I send the contact form without filling it in")
    public void sendEmpty() {
        contact().sendEmpty();
    }

    @When("I send a valid contact message")
    public void sendValid() {
        contact().send(ContactMessage.valid());
    }

    @When("I send a contact message with the email {string}")
    public void sendWithEmail(String email) {
        contact().send(ContactMessage.valid().withEmail(email));
    }

    @When("I send a contact message of {int} characters")
    public void sendWithMessageLength(int length) {
        contact().send(ContactMessage.valid().withMessage("a".repeat(length)));
    }

    @When("I send a contact message with the attachment {string} containing {string}")
    public void sendWithAttachment(String fileName, String content) {
        contact().send(ContactMessage.valid().withAttachment(new Attachment(fileName, content)));
    }

    @When("I send a contact message with the empty attachment {string}")
    public void sendWithEmptyAttachment(String fileName) {
        contact().send(ContactMessage.valid().withAttachment(Attachment.empty(fileName)));
    }

    @Then("the subject dropdown should offer the following options:")
    public void subjectOptions(List<String> expected) {
        assertThat(contactPage().subjectOptions()).hasText(expected.toArray(String[]::new));
    }

    @Then("my message should be sent successfully")
    public void messageSent() {
        assertThat(contactPage().confirmation()).isVisible();
    }
}
