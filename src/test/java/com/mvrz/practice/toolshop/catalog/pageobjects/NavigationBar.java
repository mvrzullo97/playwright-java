package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import java.util.regex.Pattern;

public class NavigationBar {

    private final Page page;

    public NavigationBar(Page page) {this.page = page;}

    public void goToCart() {
        page.getByTestId("nav-cart").click();}

    public void goToContactPage() {
        page.getByTestId("nav-contact").click();
    }

    public void goToLogInPage() {
        page.getByTestId("nav-sign-in").click();
    }

    public void goToRegistrationPage() {
        goToLogInPage();
        page.getByTestId("register-link").click();
    }

    public void openHomePage() {
        page.navigate("https://practicesoftwaretesting.com");
    }

    public void goToHomePage() {
        page.getByTestId("nav-home").click();
    }

    public void goToFavouriteList() {
        page.getByTestId("nav-menu").click();
        page.getByTestId("nav-my-favorites").click();
    }

    public String getActualPage() {return page.url();}

    public void goToAccountPage() {
        page.getByTestId("nav-menu").click();
        page.getByTestId("nav-my-account").click();
    }

    public void goToCategory(String categoryName) {
        page.getByTestId("nav-categories").click();
        page.locator(".dropdown-item")
                .getByText(categoryName, new Locator.GetByTextOptions().setExact(true))
                .click();
    }

    public void checkRelativePath(String relativePath) {
        PlaywrightAssertions.assertThat(page).hasURL(Pattern.compile(Pattern.quote(relativePath) + "$"));
    }

    public void checkUrl(String expectedUrl) {
        PlaywrightAssertions.assertThat(page).hasURL(expectedUrl);
    }

    public void reloadPage() {
        page.reload();
    }

    public void signOut() {
        page.getByTestId("nav-menu").click();
        page.getByTestId("nav-sign-out").click();
    }
}


