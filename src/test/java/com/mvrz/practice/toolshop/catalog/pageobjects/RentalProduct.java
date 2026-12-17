package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.cucumber.java.sl.In;
import org.assertj.core.api.Assertions;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class RentalProduct {

    private final Page page;

    public RentalProduct(Page page) {
        this.page = page;
    }

    public List<String> getRentalProducts() {
        page.waitForResponse(response -> response.url().contains("/products"),
                () -> {});
        return page.locator(".card-title").allInnerTexts();
    }

    public void openRentalProduct(String product) {
        page.locator(".card-title").getByText(product).click();
    }

    public boolean checkRentalSlider() {
        return page.getByRole(AriaRole.SLIDER).isVisible();
    }


    public boolean getProductQuantitySelector() {
        return page.locator(".input-group.quantity").isVisible();
    }

    public void setDuration(int expectedDuration) {
        for (int i = 1; i < expectedDuration; i++) {
            page.getByRole(AriaRole.SLIDER).press("ArrowRight");
        }
        int actualDuration = Integer.parseInt(page.locator("#duration").innerText());
        Assertions.assertThat(actualDuration).isEqualTo(expectedDuration);
    }

    public String getCostPerHour() {
        return "$"+page.getByTestId("unit-price").textContent();
    }

    public String getTotalPrice() {
        BigDecimal costPerHour = new BigDecimal(page.getByTestId("unit-price").innerText().trim());
        BigDecimal duration = new BigDecimal(page.locator("#duration").innerText().trim());
        BigDecimal total = costPerHour.multiply(duration).setScale(2, RoundingMode.HALF_UP);
        return "$" + total.toPlainString();
    }
}
