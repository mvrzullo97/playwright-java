package com.practicesoftwaretesting.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Runs every .feature file under src/test/resources/features (picked up by failsafe as *IT).
 * Tag filter and parallelism live in junit-platform.properties so they stay overridable with -D.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.practicesoftwaretesting.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "summary, io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm")
public class RunCucumberIT {
}
