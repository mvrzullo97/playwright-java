package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.NavigationBar;
import com.mvrz.practice.toolshop.catalog.pageobjects.account.ProfilePage;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.Assertions;

public class AccountStepDefinition {

    NavigationBar navigationBar;
    ProfilePage profilePage;

    @Before
    public void setupPageObjects() {
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
        profilePage = new ProfilePage(PlaywrightCucumberFixtures.getPage());
    }

    @When("he clicks on Profile")
    public void heClicksOnProfile() {
        profilePage.clickOnProfile();
    }

    @Then("the profile's details should be displayed")
    public void theProfileSDetailsShouldBeDisplayed() {
        profilePage.checkProfileFields();
    }

    @Then("the alert update message {string} should be displayed")
    public void theAlertUpdateMessageShouldBeDisplayed(String message) {
        Assertions.assertThat(profilePage.getAlertUpdateMessage()).isEqualTo(message);
    }

    @And("he clicks on Update button")
    public void heClicksOnUpdateButton() {
        profilePage.submitUpdate();
    }

    @And("he updates the {string}")
    public void updateField(String fieldName) {
        profilePage.modifyField(fieldName);
    }

    @And("he updates the password")
    public void updatePassword() {
        profilePage.updateCurrentPassword(false, false);
    }


    @Then("the alert password message {string} should be displayed")
    public void theAlertPasswordMessageShouldBeDisplayed(String message) {
        Assertions.assertThat(profilePage.getAlertPasswordMessage()).isEqualTo(message);

    }

    @When("he opens the {string} section of the account")
    public void heOpensTheSectionOfTheAccount(String sectionName) {
        profilePage.selectProfileSection(sectionName);
    }

    @Then("the empty message {string} should be displayed")
    public void theEmptyMessageShouldBeDisplayed(String expectedMessage) {
        Assertions.assertThat(profilePage.getEmptyMessage()).contains(expectedMessage);
    }

    @Then("the {string} field should contain {string}")
    public void theFieldShouldContain(String fieldUpdatedName, String expectedValue) {
        navigationBar.checkRelativePath("/profile");
        String actualValue = profilePage.getUpdatedField(fieldUpdatedName);
        Assertions.assertThat(actualValue).isEqualTo(expectedValue);
    }

    @Then("the error password message {string} should be displayed")
    public void theErrorPasswordMessageShouldBeDisplayed(String expectedErrorMessage) {
        Assertions.assertThat(profilePage.getAlertWrongPassword()).contains(expectedErrorMessage);
    }

    @And("he updates the password using a wrong current password")
    public void heUpdatesThePasswordUsingAWrongCurrentPassword() {
        profilePage.updateCurrentPassword(true, false);
    }

    @And("he updates the password with a confirmation that does not match")
    public void heUpdatesThePasswordWithAConfirmationThatDoesNotMatch() {
        profilePage.updateCurrentPassword(false, true);
    }

    @Then("the invoice of the order should be displayed with total {string}")
    public void theInvoiceOfTheOrderShouldBeDisplayedWithTotal(String expectedPrice) {
        Assertions.assertThat(profilePage.getInvoicePrice()).isEqualTo(expectedPrice);
    }
}
