package com.practicesoftwaretesting.bdd;

import com.practicesoftwaretesting.support.AllureAttachments;
import io.cucumber.java.After;

/** Attaches a full-page screenshot of the final state of every scenario to Allure. */
public class FinalScreenshotHooks {

    private final ScenarioContext ctx;

    public FinalScreenshotHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @After(order = 20)
    public void takeFinalScreenshot() {
        AllureAttachments.screenshot(ctx.page(), "Final screenshot");
    }
}
