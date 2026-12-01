package com.practicesoftwaretesting.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Password field with the "eye" button that toggles visibility. Reused by login and registration. */
public class PasswordInput {

    private final Locator root;

    public PasswordInput(Page page) {
        // why: the eye button has no accessible name, so it can only be scoped through its Angular host element
        this.root = page.locator("app-password-input");
    }

    public Locator field() {
        return root.getByLabel("Password");
    }

    public void fill(String password) {
        field().fill(password);
    }

    public void toggleVisibility() {
        root.getByRole(AriaRole.BUTTON).click();
    }
}
