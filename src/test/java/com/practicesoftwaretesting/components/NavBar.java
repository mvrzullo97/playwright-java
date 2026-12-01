package com.practicesoftwaretesting.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class NavBar {

    private final Locator root;

    public NavBar(Page page) {
        this.root = page.getByRole(AriaRole.NAVIGATION);
    }

    /** The menu button that shows the logged-in user's name; it has no stable accessible name. */
    public Locator userMenu() {
        return root.getByTestId("nav-menu");
    }
}
