# Maven: failsafe + Allure + cross-browser

`pom.xml` is the source of truth. This page explains the parts that aren't obvious.

## Phases

```
integration-test       failsafe runs RunCucumberIT (default execution: -Dbrowser, chromium by default)
                       + firefox / webkit executions when -Pcross-browser is active
post-integration-test  allure:report  ->  target/site/allure-maven-plugin/index.html
verify                 failsafe:verify fails the build if any execution had failures
```

**Why `post-integration-test`:** `failsafe:integration-test` never fails the build; only `verify` does. Generating the report in between means a red run still produces a report.

## AspectJ agent (required for `@Step`)

```xml
<argLine>
    -javaagent:"${settings.localRepository}/org/aspectj/aspectjweaver/${aspectj.version}/aspectjweaver-${aspectj.version}.jar"
</argLine>
```

`aspectjweaver` is also declared as a test dependency, so the jar is in the local repository before failsafe forks. Without the agent, `@Step` and `@Attachment` are silently ignored.

## Allure

- `allure-cucumber8-jvm` is registered as a Cucumber plugin in `RunCucumberIT`: `io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm`.
- Results go to `target/allure-results` (the `allure.results.directory` system property set by failsafe).
- `allure-maven` 3.x renders with **Allure 3**. It downloads Node.js and Allure into `.allure/` (git-ignored) on first use. History is kept in `.allure/history/`.

## Cross-browser profile

Each extra browser is its own failsafe execution, with its own `reportsDirectory` and `summaryFile` so the executions don't overwrite each other. A separate `verify` execution checks those summaries:

```xml
<execution>
    <id>firefox</id>
    <goals><goal>integration-test</goal></goals>
    <configuration>
        <reportsDirectory>${project.build.directory}/failsafe-reports-firefox</reportsDirectory>
        <summaryFile>${project.build.directory}/failsafe-reports-firefox/failsafe-summary.xml</summaryFile>
        <systemPropertyVariables><browser>firefox</browser></systemPropertyVariables>
    </configuration>
</execution>
```

All browsers write to the same `allure-results`. One report shows every browser, told apart by the `browser` parameter.

## Parallelism (`src/test/resources/junit-platform.properties`)

```properties
cucumber.filter.tags=not @wip
cucumber.execution.parallel.enabled=true
cucumber.execution.parallel.config.strategy=fixed
cucumber.execution.parallel.config.fixed.parallelism=4
cucumber.execution.parallel.config.fixed.max-pool-size=4
```

Keep these in the properties file, not in `@ConfigurationParameter`. Properties have the lowest precedence, so `-Dcucumber.filter.tags=...` can still override them.
