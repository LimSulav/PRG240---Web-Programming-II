package com.example.cucumber;

import org.junit.platform.suite.api.*;

/**
 * Runs the food review Cucumber scenarios.
 * Server must be running on localhost:8080.
 * Run with: mvn test -Dtest=RunCucumberTest -DexcludedGroups=""
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/food_review.feature")
@ConfigurationParameter(key = "cucumber.glue", value = "com.example.cucumber")
public class RunCucumberTest {}
