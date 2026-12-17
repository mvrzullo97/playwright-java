package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import java.util.Objects;

public class LogInForm {

    private final Page page;

    public LogInForm(Page page) {
        this.page = page;
    }

    public void insertCredentials(String email, String password) {
        page.getByLabel("Email address *").fill(email);
        page.getByLabel("Password *").fill(password);
    }

    public void submitLoginForm() {page.getByTestId("login-submit").click();}

    public String getErrorMessage() {return Objects.requireNonNull(page.locator(".alert-danger").textContent()).trim();}

    public void deleteField(String fieldName) {page.getByPlaceholder(fieldName).clear();}

    public void checkLoginSuccessfully() {
        PlaywrightAssertions.assertThat(page)
                .hasURL("https://practicesoftwaretesting.com/account");
    }

    public void insertEmail(String email) {
        page.getByPlaceholder("Your email").fill(email);
    }

    public void submitEmail() {
        page.getByTestId("forgot-password-submit").click();
    }

    public boolean getInvalidMark() {
        return page.getByTestId("email-error").isVisible();
    }
}
