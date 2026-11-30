package bdd.support;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

public class Hooks {

    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    @BeforeAll
    public static void launchBrowser() {
        TestContext.launchBrowser();
    }

    @AfterAll
    public static void closeBrowser() {
        TestContext.closeBrowser();
    }

    @Before
    public void openPage() {
        ctx.openPage();
    }

    @After
    public void closePage(Scenario scenario) {
        if (scenario.isFailed()) {
            // Screenshot is embedded in the Cucumber HTML report
            scenario.attach(ctx.page().screenshot(), "image/png", scenario.getName());
        }
        ctx.closePage();
    }
}
