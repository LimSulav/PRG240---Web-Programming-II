package com.example.cucumber;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FoodReviewStepDefinitions {

    private static final String BASE_URL   = "http://localhost:8080/SpringMvcHelloWorld";
    private static final String TEST_EMAIL = "cucumberfood@example.com";
    private static final String TEST_PASS  = "cucumberpass123";

    private final HttpClient   http   = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private static String jwtToken;
    private HttpResponse<String>     lastResponse;
    private Map<String, Object>      lastBody;

    @Before
    public void setUp() throws Exception {
        if (jwtToken != null) return;

        http.send(post(BASE_URL + "/api/auth/register",
                mapper.writeValueAsString(Map.of("username","CucumberFoodUser",
                        "email",TEST_EMAIL,"password",TEST_PASS)), null),
                HttpResponse.BodyHandlers.ofString());

        var resp = http.send(post(BASE_URL + "/api/auth/login",
                mapper.writeValueAsString(Map.of("email",TEST_EMAIL,"password",TEST_PASS)), null),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(),
                "Login must succeed. Is server running? Body: " + resp.body());
        jwtToken = (String) parse(resp.body()).get("token");
        assertNotNull(jwtToken);
    }

    @Given("the food review API is available")
    public void theFoodReviewApiIsAvailable() {
        assertNotNull(jwtToken, "JWT token must be available");
    }

    @When("I submit a food review with the following data:")
    public void iSubmitAFoodReviewWithTheFollowingData(DataTable dataTable) throws Exception {
        Map<String,String> row = dataTable.asMaps().get(0);

        Map<String,Object> payload = new HashMap<>();
        payload.put("userId",       1);
        payload.put("reviewerName", "Cucumber Tester");
        payload.put("foodName",     row.getOrDefault("foodName",""));
        payload.put("location",     row.getOrDefault("location",""));
        payload.put("reviewText",   row.getOrDefault("reviewText",""));

        String ratingStr = row.getOrDefault("rating","3");
        try { payload.put("rating", Integer.parseInt(ratingStr.trim())); }
        catch (NumberFormatException e) { payload.put("rating", 3); }

        lastResponse = http.send(post(BASE_URL + "/api/reviews",
                mapper.writeValueAsString(payload), jwtToken),
                HttpResponse.BodyHandlers.ofString());
        lastBody = parse(lastResponse.body());
    }

    @Then("the review should be submitted successfully")
    public void theReviewShouldBeSubmittedSuccessfully() {
        assertEquals(200, lastResponse.statusCode(),
                "Expected 200. Body: " + lastResponse.body());
        assertEquals("success", lastBody.get("status"));
    }

    @Then("the review submission should fail with validation errors")
    public void theReviewSubmissionShouldFailWithValidationErrors() {
        assertEquals(400, lastResponse.statusCode(),
                "Expected 400. Body: " + lastResponse.body());
        assertEquals("error", lastBody.get("status"));
    }

    @And("the response should contain the food name {string}")
    public void theResponseShouldContainTheFoodName(String expected) {
        @SuppressWarnings("unchecked")
        Map<String,Object> review = (Map<String,Object>) lastBody.get("review");
        assertNotNull(review, "Response must contain 'review' object");
        assertEquals(expected, review.get("foodName"));
    }

    @And("the error response should contain a message for field {string}")
    public void theErrorResponseShouldContainAMessageForField(String field) {
        @SuppressWarnings("unchecked")
        Map<String,Object> errors = (Map<String,Object>) lastBody.get("errors");
        assertNotNull(errors, "Response must contain 'errors' map");
        assertTrue(errors.containsKey(field),
                "Errors should include '" + field + "', got: " + errors.keySet());
    }

    private HttpRequest post(String url, String body, String token) {
        var b = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) b.header("Authorization","Bearer " + token);
        return b.build();
    }

    @SuppressWarnings("unchecked")
    private Map<String,Object> parse(String json) throws IOException {
        return mapper.readValue(json,
                mapper.getTypeFactory().constructMapType(Map.class,String.class,Object.class));
    }
}
