package com.example.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Employee CRUD operations via the REST API.
 *
 * These tests cover all 4 CRUD operations:
 *   CREATE  — POST   /api/employees
 *   READ    — GET    /api/employees  and  GET /api/employees/{id}
 *   UPDATE  — PUT    /api/employees/{id}
 *   DELETE  — DELETE /api/employees/{id}
 *
 * The app must be running on localhost:8080 before running these tests.
 * Run with: mvn test -Dtest=EmployeeCrudTest
 *
 * Tests run in order (@TestMethodOrder) so that:
 *   1. CREATE produces an ID that later tests can use
 *   2. READ verifies the created record exists
 *   3. UPDATE modifies the record
 *   4. DELETE removes it
 */
@DisplayName("Employee CRUD Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EmployeeCrudTest {

    private static final String BASE_URL   = "http://localhost:8080/SpringMvcHelloWorld";
    private static final String AUTH_EMAIL = "crudtest@example.com";
    private static final String AUTH_PASS  = "crudpass123";

    private static final HttpClient     httpClient   = HttpClient.newHttpClient();
    private static final ObjectMapper   objectMapper = new ObjectMapper();

    // Shared across tests — set by CREATE, used by READ/UPDATE/DELETE
    private static Long   createdEmployeeId;
    private static String jwtToken;

    // ==================== SETUP ====================

    @BeforeAll
    static void setUp() throws IOException, InterruptedException {
        // Register test user (ignore failure if already registered)
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "username", "crudtestuser",
                "email",    AUTH_EMAIL,
                "password", AUTH_PASS
        ));
        sendPost(BASE_URL + "/api/auth/register", registerPayload, null);

        // Login to get JWT token
        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email",    AUTH_EMAIL,
                "password", AUTH_PASS
        ));
        HttpResponse<String> loginResponse = sendPost(BASE_URL + "/api/auth/login", loginPayload, null);

        assertEquals(200, loginResponse.statusCode(),
                "Login must succeed before CRUD tests can run. " +
                "Is the server running on port 8080?");

        Map<String, Object> loginBody = parseBody(loginResponse.body());
        jwtToken = (String) loginBody.get("token");
        assertNotNull(jwtToken, "JWT token must be obtained from login");
    }

    // ==================== CREATE ====================

    @Test
    @Order(1)
    @DisplayName("CREATE — POST /api/employees — should save employee and return status success")
    void createEmployee_withValidData_shouldReturnSuccess() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name",          "CRUD Test Employee",
                "email",         "crudemployee@example.com",
                "contactNumber", "1234567890",
                "position",      "Tester"
        ));

        HttpResponse<String> response = sendPost(
                BASE_URL + "/api/employees", payload, jwtToken);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("success", body.get("status"),
                "Response status should be 'success'. Body: " + response.body());

        // Save the generated ID for subsequent tests
        @SuppressWarnings("unchecked")
        Map<String, Object> employee = (Map<String, Object>) body.get("employee");
        assertNotNull(employee, "Response should contain 'employee' object");
        assertNotNull(employee.get("id"), "Employee should have an auto-generated id");

        createdEmployeeId = Long.valueOf(employee.get("id").toString());
    }

    @Test
    @Order(2)
    @DisplayName("CREATE — POST /api/employees — blank name should return validation error")
    void createEmployee_withBlankName_shouldReturnValidationError() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name",          "",
                "email",         "bademp@example.com",
                "contactNumber", "9876543210",
                "position",      "Manager"
        ));

        HttpResponse<String> response = sendPost(
                BASE_URL + "/api/employees", payload, jwtToken);

        assertEquals(400, response.statusCode(),
                "Expected 400 Bad Request. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("error", body.get("status"),
                "Response status should be 'error'. Body: " + response.body());

        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) body.get("errors");
        assertNotNull(errors, "Response should contain 'errors' map");
        assertTrue(errors.containsKey("name"),
                "Errors should contain 'name' field violation");
    }

    @Test
    @Order(3)
    @DisplayName("CREATE — POST /api/employees — invalid contact number should return validation error")
    void createEmployee_withInvalidContactNumber_shouldReturnValidationError() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name",          "Bad Phone",
                "email",         "badphone@example.com",
                "contactNumber", "123",
                "position",      "Intern"
        ));

        HttpResponse<String> response = sendPost(
                BASE_URL + "/api/employees", payload, jwtToken);

        assertEquals(400, response.statusCode(),
                "Expected 400 Bad Request. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) body.get("errors");
        assertNotNull(errors);
        assertTrue(errors.containsKey("contactNumber"),
                "Errors should contain 'contactNumber' field violation");
    }

    // ==================== READ ====================

    @Test
    @Order(4)
    @DisplayName("READ — GET /api/employees — should return a non-empty list of employees")
    void getAllEmployees_shouldReturnList() throws IOException, InterruptedException {
        HttpResponse<String> response = sendGet(BASE_URL + "/api/employees", jwtToken);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        // Response is a JSON array — check it starts with [
        assertTrue(response.body().trim().startsWith("["),
                "Response should be a JSON array. Body: " + response.body());
    }

    @Test
    @Order(5)
    @DisplayName("READ — GET /api/employees/{id} — should return the employee created in CREATE test")
    void getEmployeeById_withValidId_shouldReturnEmployee() throws IOException, InterruptedException {
        assertNotNull(createdEmployeeId, "CREATE test must run first to produce an id");

        HttpResponse<String> response = sendGet(
                BASE_URL + "/api/employees/" + createdEmployeeId, jwtToken);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals(createdEmployeeId.intValue(), ((Number) body.get("id")).intValue(),
                "Returned employee ID should match the requested ID");
        assertEquals("CRUD Test Employee", body.get("name"),
                "Returned employee name should match what was created");
    }

    @Test
    @Order(6)
    @DisplayName("READ — GET /api/employees/{id} — non-existent id should return 404")
    void getEmployeeById_withNonExistentId_shouldReturn404() throws IOException, InterruptedException {
        HttpResponse<String> response = sendGet(
                BASE_URL + "/api/employees/999999", jwtToken);

        assertEquals(404, response.statusCode(),
                "Expected 404 Not Found for a non-existent employee ID");
    }

    // ==================== UPDATE ====================

    @Test
    @Order(7)
    @DisplayName("UPDATE — PUT /api/employees/{id} — should update employee fields successfully")
    void updateEmployee_withValidData_shouldReturnUpdatedEmployee() throws IOException, InterruptedException {
        assertNotNull(createdEmployeeId, "CREATE test must run first to produce an id");

        String payload = objectMapper.writeValueAsString(Map.of(
                "name",          "CRUD Test Employee Updated",
                "email",         "crudemployee@example.com",
                "contactNumber", "0987654321",
                "position",      "Senior Tester"
        ));

        HttpResponse<String> response = sendPut(
                BASE_URL + "/api/employees/" + createdEmployeeId, payload, jwtToken);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("CRUD Test Employee Updated", body.get("name"),
                "Updated name should be reflected in response");
        assertEquals("Senior Tester", body.get("position"),
                "Updated position should be reflected in response");
    }

    @Test
    @Order(8)
    @DisplayName("UPDATE — PUT /api/employees/{id} — non-existent id should return 404")
    void updateEmployee_withNonExistentId_shouldReturn404() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name",          "Ghost",
                "email",         "ghost@example.com",
                "contactNumber", "1111111111",
                "position",      "Ghost"
        ));

        HttpResponse<String> response = sendPut(
                BASE_URL + "/api/employees/999999", payload, jwtToken);

        assertEquals(404, response.statusCode(),
                "Expected 404 Not Found for non-existent employee update");
    }

    // ==================== DELETE ====================

    @Test
    @Order(9)
    @DisplayName("DELETE — DELETE /api/employees/{id} — should delete employee and return status success")
    void deleteEmployee_withValidId_shouldReturnSuccess() throws IOException, InterruptedException {
        assertNotNull(createdEmployeeId, "CREATE test must run first to produce an id");

        HttpResponse<String> response = sendDelete(
                BASE_URL + "/api/employees/" + createdEmployeeId, jwtToken);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("success", body.get("status"),
                "Response status should be 'success' after deletion");
    }

    @Test
    @Order(10)
    @DisplayName("DELETE — GET /api/employees/{id} — after deletion, id should return 404")
    void getEmployee_afterDeletion_shouldReturn404() throws IOException, InterruptedException {
        assertNotNull(createdEmployeeId, "CREATE and DELETE tests must run first");

        HttpResponse<String> response = sendGet(
                BASE_URL + "/api/employees/" + createdEmployeeId, jwtToken);

        assertEquals(404, response.statusCode(),
                "Employee should no longer exist after deletion");
    }

    @Test
    @Order(11)
    @DisplayName("DELETE — DELETE /api/employees/{id} — non-existent id should return 404")
    void deleteEmployee_withNonExistentId_shouldReturn404() throws IOException, InterruptedException {
        HttpResponse<String> response = sendDelete(
                BASE_URL + "/api/employees/999999", jwtToken);

        assertEquals(404, response.statusCode(),
                "Expected 404 Not Found when deleting a non-existent employee");
    }

    // ==================== HELPERS ====================

    private static HttpResponse<String> sendPost(String url, String body, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> sendGet(String url, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET();
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> sendPut(String url, String body, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> sendDelete(String url, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .DELETE();
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parseBody(String body) throws IOException {
        return objectMapper.readValue(body,
                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
    }
}
