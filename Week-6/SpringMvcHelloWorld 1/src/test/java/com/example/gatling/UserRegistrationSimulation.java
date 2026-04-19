package com.example.gatling;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.util.Arrays;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Gatling performance/load test for the User Registration and Login API.
 *
 * What this test does:
 *  1. Each virtual user registers a unique account via POST /api/users
 *  2. Then logs in via POST /api/auth/login to verify login works under load
 *  3. Then fetches the full user list via GET /api/users
 *  4. 10 users ramp up over 10 seconds
 *
 * Prerequisites:
 *  The Spring MVC application must be RUNNING on port 8080 BEFORE this test.
 *  Start it with run.bat, then run:
 *
 *      mvn gatling:test -Dgatling.simulationClass=com.example.gatling.UserRegistrationSimulation
 *
 * Endpoint URLs used:
 *  Register user:  POST http://localhost:8080/SpringMvcHelloWorld/api/users
 *  Login (JWT):    POST http://localhost:8080/SpringMvcHelloWorld/api/auth/login
 *  List users:     GET  http://localhost:8080/SpringMvcHelloWorld/api/users
 *
 * POST /api/users payload:
 *  { "fullName": "...", "email": "...", "phone": "...", "password": "..." }
 *
 * POST /api/auth/login payload:
 *  { "email": "...", "password": "..." }
 *
 * POST /api/auth/login success response:
 *  { "status": "success", "token": "..." }
 */
public class UserRegistrationSimulation extends Simulation {

    // HTTP base configuration
    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080/SpringMvcHelloWorld")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling/UserRegistrationSimulation");

    // User data feeder — each virtual user picks the next row (circular = never runs out)
    // Each row has a unique email so registrations don't conflict with each other
    private final FeederBuilder<Object> userFeeder = listFeeder(Arrays.asList(
            Map.of("userFullName", "Priya Sharma",   "userEmail", "priya@example.com",   "userPhone", "9800000001", "userPassword", "pass001"),
            Map.of("userFullName", "Rajan Thapa",    "userEmail", "rajan@example.com",   "userPhone", "9800000002", "userPassword", "pass002"),
            Map.of("userFullName", "Sita Rai",       "userEmail", "sita@example.com",    "userPhone", "9800000003", "userPassword", "pass003"),
            Map.of("userFullName", "Bikash Gurung",  "userEmail", "bikash@example.com",  "userPhone", "9800000004", "userPassword", "pass004"),
            Map.of("userFullName", "Anita Tamang",   "userEmail", "anita@example.com",   "userPhone", "9800000005", "userPassword", "pass005"),
            Map.of("userFullName", "Dipesh Magar",   "userEmail", "dipesh@example.com",  "userPhone", "9800000006", "userPassword", "pass006"),
            Map.of("userFullName", "Kopila Shrestha","userEmail", "kopila@example.com",  "userPhone", "9800000007", "userPassword", "pass007"),
            Map.of("userFullName", "Nabin Karki",    "userEmail", "nabin@example.com",   "userPhone", "9800000008", "userPassword", "pass008"),
            Map.of("userFullName", "Sunita Basnet",  "userEmail", "sunita@example.com",  "userPhone", "9800000009", "userPassword", "pass009"),
            Map.of("userFullName", "Roshan Bhandari","userEmail", "roshan@example.com",  "userPhone", "9800000010", "userPassword", "pass010")
    )).circular();

    // Scenario: register, login, then fetch user list
    private final ScenarioBuilder registerUserScenario = scenario("Register User")

            // Step 1: Register via POST /api/users
            // Accepts 200 (success) or 400 (duplicate email on re-run) — both OK
            .feed(userFeeder)
            .exec(
                http("Register User")
                    .post("/api/users")
                    .body(StringBody(
                        "{" +
                        "\"fullName\":\"#{userFullName}\"," +
                        "\"email\":\"#{userEmail}\"," +
                        "\"phone\":\"#{userPhone}\"," +
                        "\"password\":\"#{userPassword}\"" +
                        "}"
                    ))
                    .check(status().in(200, 400))
            )

            // Step 2: Login via POST /api/auth/login
            // AuthController expects "email" and "password" fields
            // Saves the JWT token for use in authenticated requests
            .exec(
                http("Login — Get JWT Token")
                    .post("/api/auth/login")
                    .body(StringBody(
                        "{" +
                        "\"email\":\"#{userEmail}\"," +
                        "\"password\":\"#{userPassword}\"" +
                        "}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.status").is("success"))
                    .check(jsonPath("$.token").saveAs("jwtToken"))
            )

            // Step 3: Fetch user list via GET /api/users
            // Verifies the read endpoint works under concurrent load
            .exec(
                http("Get All Users")
                    .get("/api/users")
                    .header("Authorization", "Bearer #{jwtToken}")
                    .check(status().is(200))
            );

    // Load profile: ramp 10 virtual users over 10 seconds
    {
        setUp(
                registerUserScenario.injectOpen(
                        rampUsers(10).during(10)
                )
        )
        .protocols(httpProtocol)
        .assertions(
                global().responseTime().max().lt(5000),          // No request > 5 seconds
                global().successfulRequests().percent().gt(95.0) // At least 95% success rate
        );
    }
}
