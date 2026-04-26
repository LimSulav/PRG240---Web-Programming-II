package com.example.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for FoodReview CRUD via REST API.
 * Server must be running on localhost:8080.
 * Run with: mvn test -Dtest=FoodReviewCrudTest -DexcludedGroups=""
 */
@DisplayName("FoodReview CRUD Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FoodReviewCrudTest {

    private static final String BASE = "http://localhost:8080/SpringMvcHelloWorld";
    private static final HttpClient http = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();

    private static String jwtToken;
    private static Long createdReviewId;

    @BeforeAll
    static void setUp() throws Exception {
        // Register test user
        http.send(post(BASE + "/api/auth/register",
                mapper.writeValueAsString(Map.of("username","reviewcruduser",
                        "email","reviewcrud@example.com","password","reviewpass123")), null),
                HttpResponse.BodyHandlers.ofString());

        // Login
        var resp = http.send(post(BASE + "/api/auth/login",
                mapper.writeValueAsString(Map.of("email","reviewcrud@example.com",
                        "password","reviewpass123")), null),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(), "Login must succeed. Is server running? Body: " + resp.body());
        jwtToken = (String) parse(resp.body()).get("token");
        assertNotNull(jwtToken, "Token must be present");
    }

    @Test @Order(1)
    @DisplayName("CREATE - POST /api/reviews - valid data should return success")
    void createReview_withValidData_shouldReturnSuccess() throws Exception {
        var resp = http.send(post(BASE + "/api/reviews",
                mapper.writeValueAsString(Map.of("userId",1,"reviewerName","CRUD Tester",
                        "foodName","Test Momo","location","Thamel","rating",5,
                        "reviewText","Great test food!")), jwtToken),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(), "Body: " + resp.body());
        var body = parse(resp.body());
        assertEquals("success", body.get("status"));
        @SuppressWarnings("unchecked")
        Map<String,Object> review = (Map<String,Object>) body.get("review");
        assertNotNull(review.get("id"));
        createdReviewId = Long.valueOf(review.get("id").toString());
    }

    @Test @Order(2)
    @DisplayName("CREATE - POST /api/reviews - missing food name should return 400")
    void createReview_missingFoodName_shouldReturn400() throws Exception {
        var resp = http.send(post(BASE + "/api/reviews",
                mapper.writeValueAsString(Map.of("userId",1,"location","Thamel",
                        "rating",3,"reviewText","Test review")), jwtToken),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(400, resp.statusCode(), "Body: " + resp.body());
    }

    @Test @Order(3)
    @DisplayName("CREATE - POST /api/reviews - no JWT should return 401")
    void createReview_withoutJwt_shouldReturn401() throws Exception {
        var resp = http.send(post(BASE + "/api/reviews",
                mapper.writeValueAsString(Map.of("userId",1,"foodName","Test",
                        "location","Kathmandu","rating",3,"reviewText","Test")), null),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, resp.statusCode(), "Body: " + resp.body());
    }

    @Test @Order(4)
    @DisplayName("READ - GET /api/reviews - should return list")
    void getAllReviews_shouldReturnList() throws Exception {
        var resp = http.send(HttpRequest.newBuilder().uri(URI.create(BASE + "/api/reviews"))
                .GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode());
        assertTrue(resp.body().trim().startsWith("["), "Should be JSON array");
    }

    @Test @Order(5)
    @DisplayName("READ - GET /api/reviews?sort=rating - should return sorted list")
    void getAllReviews_sortedByRating_shouldReturnList() throws Exception {
        var resp = http.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/reviews?sort=rating")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode());
        assertTrue(resp.body().trim().startsWith("["));
    }

    @Test @Order(6)
    @DisplayName("READ - GET /api/reviews/{id} - should return created review")
    void getReviewById_shouldReturnReview() throws Exception {
        assertNotNull(createdReviewId);
        var resp = http.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/reviews/" + createdReviewId)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(), "Body: " + resp.body());
        var body = parse(resp.body());
        assertEquals("Test Momo", body.get("foodName"));
    }

    @Test @Order(7)
    @DisplayName("READ - GET /api/reviews/999999 - non-existent should return 404")
    void getReviewById_nonExistent_shouldReturn404() throws Exception {
        var resp = http.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/reviews/999999")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(404, resp.statusCode());
    }

    @Test @Order(8)
    @DisplayName("UPDATE - PUT /api/reviews/{id} - should update review")
    void updateReview_shouldReturnUpdated() throws Exception {
        assertNotNull(createdReviewId);
        var resp = http.send(put(BASE + "/api/reviews/" + createdReviewId,
                mapper.writeValueAsString(Map.of("foodName","Updated Momo","location","Patan",
                        "rating",4,"reviewText","Even better updated!")), jwtToken),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(), "Body: " + resp.body());
        var body = parse(resp.body());
        assertEquals("success", body.get("status"));
    }

    @Test @Order(9)
    @DisplayName("UPDATE - PUT /api/reviews/999999 - non-existent should return 400")
    void updateReview_nonExistent_shouldReturn400or404() throws Exception {
        var resp = http.send(put(BASE + "/api/reviews/999999",
                mapper.writeValueAsString(Map.of("foodName","Ghost","location","Nowhere",
                        "rating",1,"reviewText","Ghost review")), jwtToken),
                HttpResponse.BodyHandlers.ofString());
        assertTrue(resp.statusCode() == 400 || resp.statusCode() == 404,
                "Expected 400 or 404, got: " + resp.statusCode());
    }

    @Test @Order(10)
    @DisplayName("DELETE - DELETE /api/reviews/{id} - should delete review")
    void deleteReview_shouldSucceed() throws Exception {
        assertNotNull(createdReviewId);
        var resp = http.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/reviews/" + createdReviewId))
                .header("Authorization", "Bearer " + jwtToken)
                .DELETE().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode(), "Body: " + resp.body());
        assertEquals("success", parse(resp.body()).get("status"));
    }

    @Test @Order(11)
    @DisplayName("DELETE - GET /api/reviews/{id} after deletion should return 404")
    void getReview_afterDeletion_shouldReturn404() throws Exception {
        assertNotNull(createdReviewId);
        var resp = http.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/reviews/" + createdReviewId)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(404, resp.statusCode());
    }

    // Helpers
    private static HttpRequest post(String url, String body, String token) {
        var b = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) b.header("Authorization","Bearer " + token);
        return b.build();
    }
    private static HttpRequest put(String url, String body, String token) {
        var b = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Content-Type","application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) b.header("Authorization","Bearer " + token);
        return b.build();
    }
    @SuppressWarnings("unchecked")
    private static Map<String,Object> parse(String json) throws IOException {
        return mapper.readValue(json, mapper.getTypeFactory()
                .constructMapType(Map.class,String.class,Object.class));
    }
}
