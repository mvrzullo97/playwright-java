package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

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

    public void openAccountPageFromURL(String endUrl) {
        page.navigate("https://practicesoftwaretesting.com/"+endUrl);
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

    public void checkRelativePath(String relativePath) {PlaywrightAssertions.assertThat(page).hasURL(Pattern.compile(relativePath.replaceAll("[.*+?^${}()|\\[\\]\\\\]", "\\\\$0") + "$"));}

    public void checkUrl(String expectedUrl) {PlaywrightAssertions.assertThat(page).hasURL(expectedUrl);}

    public void reloadPage() {
        page.reload();
    }

    public void signOut() {
        page.getByTestId("nav-menu").click();
        page.getByTestId("nav-sign-out").click();
    }

    public void selectLanguage(String language) {
        page.getByTestId("language-select").click();
        page.waitForResponse(response ->
                response.url().contains("/assets/i18n/"+ language.toLowerCase() +".json")
        && response.request().method().equals("GET"), () -> {
            page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions().setName(language).setExact(true)).click();
        });
    }

    public void checkTranslation(String home, String contact, String signIn) {
        assertThat(page.getByTestId("nav-home").textContent()).isEqualTo(home);
        assertThat(page.getByTestId("nav-contact").textContent()).isEqualTo(contact);
        assertThat(page.getByTestId("nav-sign-in").textContent()).isEqualTo(signIn);
    }

    public void openPrivacyPolicy() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Privacy Policy")).click();
    }

    public void openForgotPasswordPage() {
        goToLogInPage();
        page.getByTestId("forgot-password-link").click();
    }

    public void openChatAssistant() {page.getByTestId("chat-toggle").click();}

    public void closeChatAssistant() {page.getByTestId("chat-close").click();}
}


