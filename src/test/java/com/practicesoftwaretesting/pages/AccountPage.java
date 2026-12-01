package com.practicesoftwaretesting.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.practicesoftwaretesting.components.NavBar;

public class AccountPage {

    public static final String PATH = "/account";

    private final Page page;

    public AccountPage(Page page) {
        this.page = page;
    }

    public Locator title() {
        return page.getByTestId("page-title");
    }

    public NavBar navBar() {
        return new NavBar(page);
    }
}
