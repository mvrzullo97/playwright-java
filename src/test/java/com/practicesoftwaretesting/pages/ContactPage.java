package com.practicesoftwaretesting.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;
import com.practicesoftwaretesting.components.FieldErrors;
import com.practicesoftwaretesting.domain.Attachment;
import com.practicesoftwaretesting.domain.ContactMessage;

import java.nio.charset.StandardCharsets;

public class ContactPage {

    private final Page page;

    public ContactPage(Page page) {
        this.page = page;
    }

    public ContactPage open() {
        page.navigate("/contact");
        return this;
    }

    public ContactPage fill(ContactMessage message) {
        page.getByLabel("First name").fill(message.firstName());
        page.getByLabel("Last name").fill(message.lastName());
        page.getByLabel("Email address").fill(message.email());
        subject().selectOption(new SelectOption().setLabel(message.subject()));
        page.getByLabel("Message").fill(message.message());
        message.attachment().ifPresent(this::attach);
        return this;
    }

    public ContactPage submit() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Send")).click();
        return this;
    }

    public Locator subjectOptions() {
        return subject().getByRole(AriaRole.OPTION, new Locator.GetByRoleOptions().setDisabled(false));
    }

    public Locator confirmation() {
        return page.getByText("Thanks for your message! We will contact you shortly.");
    }

    public FieldErrors errors() {
        return new FieldErrors(page);
    }

    private Locator subject() {
        return page.getByLabel("Subject");
    }

    private void attach(Attachment attachment) {
        page.getByLabel("Attachment").setInputFiles(new FilePayload(
                attachment.fileName(), "text/plain", attachment.content().getBytes(StandardCharsets.UTF_8)));
    }
}
