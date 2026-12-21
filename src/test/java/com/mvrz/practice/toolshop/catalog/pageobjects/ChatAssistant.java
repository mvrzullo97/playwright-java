package com.mvrz.practice.toolshop.catalog.pageobjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.assertj.core.api.Assertions;

import java.util.List;

public class ChatAssistant {
    private final Page page;


    public ChatAssistant(Page page) {
        this.page = page;
    }

    private Locator lastMessage() {
        return page.locator(".chat-message").last();
    }

    public void checkLastMessage(String expectedMessage) {
        PlaywrightAssertions.assertThat(lastMessage().locator(".message-content"))
                .containsText(expectedMessage);
    }

    public void checkOptions(List<String> expectedOptions) {
        PlaywrightAssertions.assertThat(lastMessage().locator(".action-btn"))
                .hasText(expectedOptions.toArray(new String[0]));
    }

    public void checkProducts(List<String> expectedProducts) {
        PlaywrightAssertions.assertThat(lastMessage().locator(".product-name"))
                .hasText(expectedProducts.toArray(new String[0]));
    }

    public void checkChatIsClosed() {
        PlaywrightAssertions.assertThat(page.getByTestId("chat-window")).isHidden();
    }

    public void selectOption(String option) {
        lastMessage().locator(".action-btn")
                .getByText(option, new Locator.GetByTextOptions().setExact(true)).click();
    }

    public void sendMessage(String message) {
        page.getByTestId("chat-input").fill(message);
        page.getByTestId("chat-send").click();
    }

    public void openProduct(String productName) {
        page.getByTestId("chat-product").getByText(productName,
                new Locator.GetByTextOptions().setExact(true)).click();
    }

    public List<String> getOrderSummary() {
        checkLastMessage("Would you like to add this to your cart?"); // summary is complete
        List<String> messages = page.locator(".message-content").allInnerTexts();
        return messages.subList(messages.lastIndexOf("Order Summary:") + 1, messages.size());
    }

    public String getLastMessage() {
        return lastMessage().locator(".message-content").textContent();
    }

    public List<String> getAllChatMessages() {
        return page.locator(".message-content").allTextContents()
                .stream()
                .map(String::trim)
                .toList();
    }

    public void checkInfos(String street, String city, String state) {
        List<String> results = getAllChatMessages();
        Assertions.assertThat(results).contains(street, city, state);
    }
}
