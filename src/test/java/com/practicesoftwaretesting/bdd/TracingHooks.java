package com.practicesoftwaretesting.bdd;

import com.microsoft.playwright.Tracing;
import com.practicesoftwaretesting.config.PlaywrightConfig;
import com.practicesoftwaretesting.support.AllureAttachments;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.nio.file.Path;
import java.util.UUID;

/** Records a Playwright trace for every scenario and attaches it to the Allure result. */
public class TracingHooks {

    private final ScenarioContext ctx;

    public TracingHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 10)
    public void startTracing() {
        ctx.browserContext().tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(true).setSources(true));
    }

    @After(order = 10)
    public void stopTracing(Scenario scenario) {
        var name = scenario.getName().replaceAll("\\W+", "_") + "-" + PlaywrightConfig.browserName()
                + "-" + UUID.randomUUID().toString().substring(0, 8);
        var zip = Path.of("target", "traces", name + ".zip");
        ctx.browserContext().tracing().stop(new Tracing.StopOptions().setPath(zip));
        AllureAttachments.trace(zip);
    }
}
