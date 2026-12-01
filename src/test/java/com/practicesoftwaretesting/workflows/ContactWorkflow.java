package com.practicesoftwaretesting.workflows;

import com.microsoft.playwright.Page;
import com.practicesoftwaretesting.domain.ContactMessage;
import com.practicesoftwaretesting.pages.ContactPage;
import io.qameta.allure.Step;

public class ContactWorkflow {

    private final Page page;

    public ContactWorkflow(Page page) {
        this.page = page;
    }

    @Step("Open the contact page")
    public ContactPage openContactPage() {
        return new ContactPage(page).open();
    }

    @Step("Send a contact message")
    public ContactPage send(ContactMessage message) {
        return new ContactPage(page).fill(message).submit();
    }

    @Step("Send the contact form without filling it in")
    public ContactPage sendEmpty() {
        return new ContactPage(page).submit();
    }
}
