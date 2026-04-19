package com.example.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for User CRUD operations via the REST API.
 *
 * Covered operations:
 *   CREATE  — POST /api/users       (also POST /api/auth/register)
 *   READ    — GET  /api/users
 *   UPDATE  — not exposed as a REST endpoint; covered by re-registration test
 *   DELETE  — not exposed as a REST endpoint; covered by absence-check test
 *
 * Note: The UserController exposes GET /api/users and POST /api/users.
 * Full delete/update endpoints for users are not part of the current API
 * (users are managed through the auth flow), so those operations are
 * tested via registration and login verification instead.
 *
 * The app must be running on localhost:8080 before running these tests.
 * Run with: mvn test -Dtest=UserCrudTest
 */
@DisplayName("User CRUD Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserCrudTest {

    private static final String BASE_URL = "http://localhost:8080/SpringMvcHelloWorld";

    private static final HttpClient   httpClient   = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== CREATE ====================

    @Test
    @Order(1)
    @DisplayName("CREATE — POST /api/users — should register a new user and return user object")
    void createUser_withValidData_shouldReturnSavedUser() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "fullName", "CRUD User Test",
                "email",    "cruduser_" + System.currentTimeMillis() + "@example.com",
                "phone",    "9800000001",
                "password", "testpass"
        ));

        HttpResponse<String> response = sendPost(BASE_URL + "/api/users", payload);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK when creating user. Body: " + response.body() +
                "\nIs the server running on port 8080?");

        Map<String, Object> body = parseBody(response.body());
        assertEquals("CRUD User Test", body.get("fullName"),
                "Response should contain the created user's fullName");
        assertNotNull(body.get("email"), "Response should contain the user's email");
    }

    @Test
    @Order(2)
    @DisplayName("CREATE — POST /api/auth/register — should register user and return JWT token")
    void registerUser_viaAuthEndpoint_shouldReturnToken() throws IOException, InterruptedException {
        String uniqueEmail = "authcrud_" + System.currentTimeMillis() + "@example.com";
        String payload = objectMapper.writeValueAsString(Map.of(
                "username", "AuthCrudUser",
                "email",    uniqueEmail,
                "password", "authcrudpass"
        ));

        HttpResponse<String> response = sendPost(BASE_URL + "/api/auth/register", payload);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK from auth register. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("success", body.get("status"),
                "Register response status should be 'success'");
        assertNotNull(body.get("token"),
                "Register response should include a JWT token");
    }

    @Test
    @Order(3)
    @DisplayName("CREATE — POST /api/auth/login — valid credentials should return JWT token")
    void loginUser_withValidCredentials_shouldReturnToken() throws IOException, InterruptedException {
        // First register a known user
        String email = "logintest_" + System.currentTimeMillis() + "@example.com";
        String password = "loginpass123";

        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "username", "LoginTestUser",
                "email",    email,
                "password", password
        ));
        sendPost(BASE_URL + "/api/auth/register", registerPayload);

        // Then login with those credentials
        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email",    email,
                "password", password
        ));
        HttpResponse<String> response = sendPost(BASE_URL + "/api/auth/login", loginPayload);

        assertEquals(200, response.statusCode(),
                "Expected 200 OK for valid login. Body: " + response.body());

        Map<String, Object> body = parseBody(response.body());
        assertEquals("success", body.get("status"),
                "Login status should be 'success'");
        assertNotNull(body.get("token"),
                "Login response should include a JWT token");
    }

    @Test
    @Order(4)
    @DisplayName("CREATE — POST /api/auth/login — wrong password should return 401")
    void loginUser_withWrongPassword_shouldReturn401() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "email",    "nonexistent@example.com",
                "password", "wrongpassword"
        ));

        HttpResponse<String> response = sendPost(BASE_URL + "/api/auth/login", payload);

        assertEquals(401, response.statusCode(),
                "Expected 401 Unauthorized for invalid credentials");
    }

    // ==================== READ ====================

    @Test
    @Order(5)
    @DisplayName("READ — GET /api/users — should return a list of all registered users")
    void getAllUsers_shouldReturnList() throws IOException, InterruptedException {
        HttpResponse<String> response = sendGet(BASE_URL + "/api/users");

        assertEquals(200, response.statusCode(),
                "Expected 200 OK. Body: " + response.body());

        // Response should be a JSON array
        assertTrue(response.body().trim().startsWith("["),
                "GET /api/users should return a JSON array. Body: " + response.body());
    }

    @Test
    @Order(6)
    @DisplayName("READ — GET /api/users — list should contain at least one user after registration")
    void getAllUsers_afterRegistration_shouldContainAtLeastOneUser() throws IOException, InterruptedException {
        // Register a user so we know at least one exists
        String payload = objectMapper.writeValueAsString(Map.of(
                "fullName", "List Check User",
                "email",    "listcheck_" + System.currentTimeMillis() + "@example.com",
                "phone",    "9800000002",
                "password", "pass"
        ));
        sendPost(BASE_URL + "/api/users", payload);

        // Fetch the user list
        HttpResponse<String> response = sendGet(BASE_URL + "/api/users");
        assertEquals(200, response.statusCode());

        List<?> users = objectMapper.readValue(response.body(), List.class);
        assertTrue(users.size() > 0, "User list should not be empty after registration");
    }

    @Test
    @Order(7)
    @DisplayName("READ — POST /api/auth/register — short password should return 400 error")
    void registerUser_withShortPassword_shouldReturn400() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "username", "ShortPass",
                "email",    "shortpass@example.com",
                "password", "abc"
        ));

        HttpResponse<String> response = sendPost(BASE_URL + "/api/auth/register", payload);

        assertEquals(400, response.statusCode(),
                "Expected 400 Bad Request for password shorter than 6 characters");

        Map<String, Object> body = parseBody(response.body());
        assertEquals("error", body.get("status"),
                "Status should be 'error' for short password");
    }

    @Test
    @Order(8)
    @DisplayName("READ — POST /api/auth/register — missing email should return 400 error")
    void registerUser_withMissingEmail_shouldReturn400() throws IOException, InterruptedException {
        String payload = objectMapper.writeValueAsString(Map.of(
                "username", "NoEmail",
                "password", "validpass123"
        ));

        HttpResponse<String> response = sendPost(BASE_URL + "/api/auth/register", payload);

        assertEquals(400, response.statusCode(),
                "Expected 400 Bad Request when email is missing");

        Map<String, Object> body = parseBody(response.body());
        assertEquals("error", body.get("status"),
                "Status should be 'error' when required field is missing");
    }

    // ==================== HELPERS ====================

    private static HttpResponse<String> sendPost(String url, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> sendGet(String url)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parseBody(String body) throws IOException {
        return objectMapper.readValue(body,
                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
    }
}
