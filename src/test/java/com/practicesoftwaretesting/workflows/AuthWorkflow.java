package com.practicesoftwaretesting.workflows;

import com.microsoft.playwright.Page;
import com.practicesoftwaretesting.domain.Customer;
import com.practicesoftwaretesting.pages.LoginPage;
import io.qameta.allure.Step;

public class AuthWorkflow {

    private final Page page;

    public AuthWorkflow(Page page) {
        this.page = page;
    }

    @Step("Open the login page")
    public LoginPage openLoginPage() {
        return new LoginPage(page).open();
    }

    @Step("Log in with email \"{0}\"")
    public void login(String email, String password) {
        var loginPage = new LoginPage(page).fillEmail(email);
        loginPage.password().fill(password);
        loginPage.submit();
    }

    public void loginAs(Customer customer) {
        login(customer.email(), customer.password());
    }

    @Step("Submit the login form without credentials")
    public void submitEmpty() {
        new LoginPage(page).submit();
    }
}
