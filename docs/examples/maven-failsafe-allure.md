# Maven: failsafe + Allure

All tests are integration tests (`*IT`). They are run by `maven-failsafe-plugin` in `integration-test`. The Allure report is generated in `post-integration-test`, before `verify` fails the build on test failures.

## pom.xml (relevant parts)

```xml
<properties>
    <maven.compiler.release>21</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <playwright.version>1.63.0</playwright.version>
    <allure.version>2.29.1</allure.version>
    <aspectj.version>1.9.24</aspectj.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.junit</groupId>
            <artifactId>junit-bom</artifactId>
            <version>${junit.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-bom</artifactId>
            <version>${allure.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- playwright, junit-jupiter, junit-platform-suite, cucumber-*, assertj-core: unchanged, all <scope>test</scope> -->
    <dependency>
        <groupId>io.qameta.allure</groupId>
        <artifactId>allure-junit5</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>io.qameta.allure</groupId>
        <artifactId>allure-cucumber7-jvm</artifactId>
        <scope>test</scope>
    </dependency>
    <!-- Declared so it is downloaded; used as -javaagent below to weave @Step -->
    <dependency>
        <groupId>org.aspectj</groupId>
        <artifactId>aspectjweaver</artifactId>
        <version>${aspectj.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-failsafe-plugin</artifactId>
            <version>3.5.6</version>
            <configuration>
                <argLine>
                    -javaagent:"${settings.localRepository}/org/aspectj/aspectjweaver/${aspectj.version}/aspectjweaver-${aspectj.version}.jar"
                </argLine>
                <systemPropertyVariables>
                    <allure.results.directory>${project.build.directory}/allure-results</allure.results.directory>
                </systemPropertyVariables>
            </configuration>
            <executions>
                <execution>
                    <goals>
                        <goal>integration-test</goal>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>

        <plugin>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-maven</artifactId>
            <version>2.15.2</version>
            <configuration>
                <reportVersion>2.32.0</reportVersion>
                <resultsDirectory>allure-results</resultsDirectory>
            </configuration>
            <executions>
                <execution>
                    <id>allure-report</id>
                    <phase>post-integration-test</phase>
                    <goals>
                        <goal>report</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## Notes

- **Why `post-integration-test`:** failsafe's `integration-test` goal never fails the build. Only `verify` does. Binding `allure:report` between them means a red run still produces a report.
- The report ends up in `target/site/allure-maven-plugin/index.html`. Use `mvn allure:serve` to view it locally with a web server.
- Without the AspectJ agent, `@Step` and `@Attachment` annotations are silently ignored.
- Allure categories and environment info: put `categories.json` and `environment.properties` in `src/test/resources/allure/` and copy them into `allure-results` (e.g. with `maven-resources-plugin` in `pre-integration-test`).
