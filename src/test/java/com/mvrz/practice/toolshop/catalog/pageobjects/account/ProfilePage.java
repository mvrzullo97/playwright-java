package com.mvrz.practice.toolshop.catalog.pageobjects.account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Assertions;

import java.util.Objects;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ProfilePage {

    private final Page page;
    private final Locator firstName;
    private final Locator lastName;
    private final Locator email;
    private final Locator phone;
    private final Locator street;
    private final Locator postalCode;
    private final Locator city;
    private final Locator state;
    private final Locator country;

    public ProfilePage(Page page) {
        this.page = page;
        this.firstName = page.getByTestId("first-name");
        this.lastName = page.getByTestId("last-name");
        this.email = page.getByTestId("email");
        this.phone = page.getByTestId("phone");
        this.street = page.getByTestId("street");
        this.postalCode = page.getByTestId("postal_code");
        this.city = page.getByTestId("city");
        this.state = page.getByTestId("state");
        this.country = page.getByTestId("country");
    }

    public void clickOnProfile() {
        page.getByTestId("nav-profile").click();
    }

    public void checkProfileFields() {
        SoftAssertions.assertSoftly(soft -> {
            soft.check(() -> assertThat(firstName).isVisible());
            soft.check(() -> assertThat(lastName).isVisible());
            soft.check(() -> assertThat(email).isVisible());
            soft.check(() -> assertThat(phone).isVisible());
            soft.check(() -> assertThat(street).isVisible());
            soft.check(() -> assertThat(postalCode).isVisible());
            soft.check(() -> assertThat(city).isVisible());
            soft.check(() -> assertThat(state).isVisible());
            soft.check(() -> assertThat(country).isVisible());
        });
    }

    public String getFirstName() {return valueOf(firstName);}

    public String getLastName() {return valueOf(lastName);}

    public String getEmail() {return valueOf(email);}

    public String getPhone() {return valueOf(phone);}

    public String getStreet() {return valueOf(street);}

    public String getPostalCode() {return valueOf(postalCode);}

    public String getCity() {return valueOf(city);}

    public String getState() {return valueOf(state);}

    public String getCountry() {return valueOf(country);}

    private String valueOf(Locator field) {
        assertThat(email).not().hasValue("");
        return field.inputValue();
    }

    public String getAlertUpdateMessage() {
        return page.getByRole(AriaRole.ALERT).textContent();
    }

    public void submitUpdate() {
        page.waitForResponse(response ->
                        response.url().contains("/users")
                                && response.status() == 200
                                && response.request().method().equals("PUT"),
                () -> {
            page.getByTestId("update-profile-submit").click();
        });

    }

    public void modifyField(String fieldName) {
        page.waitForResponse(response ->
                response.url().endsWith("/users/me")
                && response.status() == 200
                && response.request().method().equals("GET"),
                () -> {});
        if (Objects.equals(fieldName, "Phone") || Objects.equals(fieldName, "Postal code")) {
            page.getByLabel(fieldName).fill("12345678");
        } else {
            page.getByLabel(fieldName).fill("Updated field");
        }

    }

    public void updateCurrentPassword(boolean wrongCurrentPassword, boolean wrongConfirmationPassword) {
        page.getByTestId("current-password").fill(wrongCurrentPassword ? "Wrong@123" : "Alessiomarzullo@12345");
        page.getByTestId("new-password").fill("EFGefg@6789");
        page.getByTestId("new-password-confirm").fill(wrongConfirmationPassword ? "AAAASS@123432" : "EFGefg@6789");

        page.waitForResponse(response -> response.url().endsWith("/users/change-password")
        && response.request().method().equals("POST"), () -> {
            page.getByTestId("change-password-submit").click();
        });
    }

    public String getAlertPasswordMessage() {
        return page.getByRole(AriaRole.ALERT).textContent();
    }

    public void selectProfileSection(String sectionName) {
        page.locator(".btn-group-vertical").getByText(sectionName).click();
    }

    public String getEmptyMessage() {
       return page.locator("[data-test='page-title'] + div").innerText().trim();
    }

    public String getUpdatedField(String fieldName) {
        assertThat(page.getByLabel(fieldName)).hasValue(Pattern.compile(".+"));
        return page.getByLabel(fieldName).inputValue();
    }

    public String getAlertWrongPassword() {
        return page.getByRole(AriaRole.ALERT).textContent();
    }

    public String getInvoicePrice() {
        Locator row = page.locator("tr");
        return row.locator("td").nth(3).textContent().trim();
    }
}
