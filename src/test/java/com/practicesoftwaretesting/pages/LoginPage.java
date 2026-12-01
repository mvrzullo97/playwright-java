package com.practicesoftwaretesting.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.practicesoftwaretesting.components.FieldErrors;
import com.practicesoftwaretesting.components.PasswordInput;

public class LoginPage {

    public static final String PATH = "/auth/login";

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public LoginPage open() {
        page.navigate(PATH);
        return this;
    }

    public LoginPage fillEmail(String email) {
        page.getByLabel("Email address").fill(email);
        return this;
    }

    public PasswordInput password() {
        return new PasswordInput(page);
    }

    public void submit() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }

    public FieldErrors errors() {
        return new FieldErrors(page);
    }
}
