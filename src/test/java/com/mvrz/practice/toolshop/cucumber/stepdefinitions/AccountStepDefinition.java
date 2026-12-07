package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.mvrz.practice.toolshop.catalog.pageobjects.NavigationBar;
import com.mvrz.practice.toolshop.catalog.pageobjects.account.ProfilePage;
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
        profilePage.updateCurrentPassword();
    }


    @Then("the alert password message {string} should be displayed")
    public void theAlertPasswordMessageShouldBeDisplayed(String message) {
        Assertions.assertThat(profilePage.getAlertPasswordMessage()).isEqualTo(message);

    }
}
