package com.example.cucumber;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Cucumber step definitions for the Employee registration form workflow.
 *
 * These steps simulate the client-side workflow of filling in the Employee form
 * and submitting it to the REST API (POST /employee/api/employees), similar to how
 * Postman would send requests. The application must be running on localhost:8080
 * for these tests to work.
 *
 * Postman collection:
 *   1. POST /SpringMvcHelloWorld/api/auth/register  -- register a user
 *   2. POST /SpringMvcHelloWorld/api/auth/login     -- login, copy the "token" from response
 *   3. POST /SpringMvcHelloWorld/employee/api/employees
 *      Header: Authorization: Bearer <token>
 *      Body:   { "name":"...", "email":"...", "contactNumber":"...", "position":"..." }
 */
public class EmployeeFormStepDefinitions {

    // IMPORTANT: The employee API lives under /employee/api/employees
    // NOT /api/employees — that path does not exist.
    private static final String BASE_URL = "http://localhost:8080/SpringMvcHelloWorld";

    private static final String TEST_EMAIL    = "testuser@example.com";
    private static final String TEST_PASSWORD = "testpass123";
    private static final String TEST_FULLNAME = "Test User";
    private static final String TEST_PHONE    = "0000000000";

    private final HttpClient   httpClient    = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper  = new ObjectMapper();

    private String jwtToken;
    private HttpResponse<String>     lastResponse;
    private Map<String, Object>      lastResponseBody;

    /**
     * Before each scenario: register a test user and log in to get a JWT token.
     * Skipped if jwtToken is already set (reuse across scenarios in the same run).
     */
    @Before
    public void setUp() throws IOException, InterruptedException {
        if (jwtToken != null) return;

        // ── Step 1: Register the test user via the JSON REST endpoint ──────────
        // POST /api/auth/register  { fullName, email, phone, password }
        // (we use "N/A" for phone as AuthController does internally)
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "username", TEST_FULLNAME,
                "email",    TEST_EMAIL,
                "password", TEST_PASSWORD
        ));
        HttpRequest registerRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registerPayload))
                .build();
        // Ignore the response — user may already exist from a previous run
        httpClient.send(registerRequest, HttpResponse.BodyHandlers.ofString());

        // ── Step 2: Log in via POST /api/auth/login { email, password } ────────
        // AuthController.login() expects "email" and "password" fields (NOT "username")
        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email",    TEST_EMAIL,
                "password", TEST_PASSWORD
        ));
        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginPayload))
                .build();
        HttpResponse<String> loginResponse =
                httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

        @SuppressWarnings("unchecked")
        Map<String, Object> loginBody = objectMapper.readValue(
                loginResponse.body(),
                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
        jwtToken = (String) loginBody.get("token");
        assertNotNull(jwtToken, "Failed to obtain JWT token. Is the server running on port 8080?");
    }

    // ── Scenario steps ─────────────────────────────────────────────────────────

    @Given("the employee registration API is available")
    public void theEmployeeRegistrationApiIsAvailable() {
        assertNotNull(jwtToken, "JWT token should be available after setup");
    }

    @When("I fill in the employee form with the following data:")
    public void iFillInTheEmployeeFormWithTheFollowingData(DataTable dataTable)
            throws IOException, InterruptedException {

        Map<String, String> formData = dataTable.asMaps().get(0);

        // Use HashMap (not Map.of) because values may be empty strings for invalid-data tests
        java.util.HashMap<String, String> payload = new java.util.HashMap<>();
        payload.put("name",          formData.getOrDefault("name", ""));
        payload.put("email",         formData.getOrDefault("email", ""));
        payload.put("contactNumber", formData.getOrDefault("contactNumber", ""));
        payload.put("position",      formData.getOrDefault("position", ""));

        String jsonPayload = objectMapper.writeValueAsString(payload);

        // POST to /employee/api/employees (NOT /api/employees)
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/employee/api/employees"))
                .header("Content-Type",  "application/json")
                .header("Authorization", "Bearer " + jwtToken)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        lastResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        lastResponseBody = objectMapper.readValue(
                lastResponse.body(),
                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
    }

    /**
     * Success: expects HTTP 200 and { "status": "success", "employee": { ... } }
     */
    @Then("the employee should be registered successfully")
    public void theEmployeeShouldBeRegisteredSuccessfully() {
        assertEquals(200, lastResponse.statusCode(),
                "Expected HTTP 200 OK but got " + lastResponse.statusCode() +
                ". Body: " + lastResponse.body());
        assertEquals("success", lastResponseBody.get("status"),
                "Expected status=success in body: " + lastResponse.body());
    }

    /**
     * Failure: expects HTTP 400 and { "status": "error", "errors": { ... } }
     */
    @Then("the registration should fail with validation errors")
    public void theRegistrationShouldFailWithValidationErrors() {
        assertEquals(400, lastResponse.statusCode(),
                "Expected HTTP 400 Bad Request but got " + lastResponse.statusCode() +
                ". Body: " + lastResponse.body());
        assertEquals("error", lastResponseBody.get("status"),
                "Expected status=error in body: " + lastResponse.body());
    }

    /**
     * Checks that the response's "employee" object has the expected name.
     * Response body: { "status": "success", "employee": { "name": "...", ... } }
     */
    @And("the response should contain the employee name {string}")
    public void theResponseShouldContainTheEmployeeName(String expectedName) {
        @SuppressWarnings("unchecked")
        Map<String, Object> employee = (Map<String, Object>) lastResponseBody.get("employee");
        assertNotNull(employee, "Response should contain an 'employee' object. Body: " + lastResponse.body());
        assertEquals(expectedName, employee.get("name"),
                "Employee name mismatch in response body: " + lastResponse.body());
    }

    /**
     * Checks that the "errors" map in the response contains a message for the given field.
     * Response body: { "status": "error", "errors": { "fieldName": "message" } }
     */
    @And("the error response should contain a message for field {string}")
    public void theErrorResponseShouldContainAMessageForField(String fieldName) {
        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) lastResponseBody.get("errors");
        assertNotNull(errors, "Response should contain an 'errors' map. Body: " + lastResponse.body());
        assertTrue(errors.containsKey(fieldName),
                "Errors should include field '" + fieldName + "', but got: " + errors.keySet());
    }
}
