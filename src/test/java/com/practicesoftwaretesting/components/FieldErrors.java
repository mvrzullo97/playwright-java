package com.practicesoftwaretesting.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Validation messages shown by any form on the site. They have no role or label;
 * each one carries data-test="&lt;field&gt;-error" (e.g. email-error, login-error).
 */
public class FieldErrors {

    private final Page page;

    public FieldErrors(Page page) {
        this.page = page;
    }

    public Locator of(String field) {
        return page.getByTestId(field + "-error");
    }
}
