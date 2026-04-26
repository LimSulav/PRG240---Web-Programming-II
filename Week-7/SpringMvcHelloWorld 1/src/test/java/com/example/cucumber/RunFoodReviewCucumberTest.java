package com.example.cucumber;

import org.junit.platform.suite.api.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/food_review.feature")
@ConfigurationParameter(key = "cucumber.glue", value = "com.example.cucumber")
public class RunFoodReviewCucumberTest {}
