package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.mvrz.practice.toolshop.catalog.pageobjects.ChatAssistant;
import com.mvrz.practice.toolshop.catalog.pageobjects.*;
import com.mvrz.practice.toolshop.fixtures.PlaywrightCucumberFixtures;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.Assertions;

import java.util.List;

public class ChatAssistantStepDefinition {

    ChatAssistant chatAssistant;
    NavigationBar navigationBar;


    @Before
    public void setupPageObjects() {
        chatAssistant = new ChatAssistant(PlaywrightCucumberFixtures.getPage());
        navigationBar = new NavigationBar(PlaywrightCucumberFixtures.getPage());
    }

    @And("he opens the chat assistant")
    public void heOpensTheChatAssistant() {navigationBar.openChatAssistant();}

    @Then("the chat message {string} should be displayed")
    public void theChatMessageShouldBeDisplayed(String expectedMessageContent) {
        chatAssistant.checkLastMessage(expectedMessageContent);
    }

    @And("the chat options should be:")
    public void theChatOptionsShouldBe(List<String> expectedOptions) {
        chatAssistant.checkOptions(expectedOptions);
    }

    @When("he closes the chat assistant")
    public void heClosesTheChatAssistant() {navigationBar.closeChatAssistant();}

    @Then("the chat assistant should not be displayed")
    public void theChatAssistantShouldNotBeDisplayed() {chatAssistant.checkChatIsClosed();}

    @When("he chooses {string} in the chat")
    public void heChoosesInTheChat(String option) {chatAssistant.selectOption(option);}

    @And("he sends {string} in the chat")
    public void heSendsInTheChat(String message) {chatAssistant.sendMessage(message);}

    @And("he opens {string} from the chat")
    public void heOpensFromTheChat(String productName) {
        chatAssistant.openProduct(productName);
    }

    @And("the chat products should be:")
    public void theChatProductsShouldBe(List<String> expectedProducts) {
        chatAssistant.checkProducts(expectedProducts);
    }

    @Then("the chat order summary should show {string}, quantity {string} and total {string}")
    public void theChatOrderSummaryShouldShowQuantityAndTotal(String productName, String expectedQuantity, String expectedTotal) {
        Assertions.assertThat(chatAssistant.getOrderSummary())
                .contains(productName, expectedQuantity, expectedTotal);
    }
}
