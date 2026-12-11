package com.mvrz.practice.toolshop.cucumber.stepdefinitions;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Tracing;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ScenarioTracingFixtures {
    @Before
    public void setupTracing() {
        BrowserContext context = PlaywrightCucumberFixtures.getBrowserContext();
        context.tracing().start(
                new Tracing.StartOptions()
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true)
        );
    }

    @After
    public void recordTraces(Scenario scenario) throws IOException {
        String traceName = toSafeFileName(scenario.getName()) + "-line" + scenario.getLine();

        BrowserContext context = PlaywrightCucumberFixtures.getBrowserContext();

        String uri = scenario.getUri().toString();
        String featureName = toSafeFileName(
                uri.substring(uri.lastIndexOf('/') + 1).replace(".feature", ""));

        Path traceDirectory = Paths.get("target", "traces", "cucumber-traces", featureName);
        Files.createDirectories(traceDirectory);

        context.tracing().stop(
                new Tracing.StopOptions()
                        .setPath(traceDirectory.resolve("trace-" + traceName + ".zip"))
        );
    }

    private static String toSafeFileName(String name) {
        String safe = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")   // virgolette, :, ?, spazi, ecc. → "-"
                .replaceAll("(^-|-$)", "");      // niente "-" iniziali/finali
        return safe.length() > 100 ? safe.substring(0, 100) : safe;
    }



/*
    @After
    public void recordTraces(Scenario scenario) throws IOException {
        String traceName = scenario.getName().replace(" ", "-").toLowerCase();
        BrowserContext context = PlaywrightCucumberFixtures.getBrowserContext();

        String featureName = Paths.get(scenario.getUri())
                .getFileName().toString().replace(".feature", "");

        Path traceDirectory = Paths.get(
                "target/traces/cucumber-traces/" + featureName
        );
        Files.createDirectories(traceDirectory);

        context.tracing().stop(
                new Tracing.StopOptions()
                        .setPath(traceDirectory.resolve("trace-" + traceName + ".zip"))
        );
    }

 */
}

