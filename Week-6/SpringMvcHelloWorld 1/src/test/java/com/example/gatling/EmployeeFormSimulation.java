package com.example.gatling;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Gatling performance/load test for the Employee Registration API.
 *
 * ─── What this test does ───────────────────────────────────────────────────
 *  1. Each virtual user registers an account via POST /api/auth/register
 *  2. Logs in via POST /api/auth/login and saves the JWT token
 *  3. POSTs a unique employee record to POST /employee/api/employees
 *  4. 10 users ramp up over 10 seconds
 *
 * ─── Prerequisites ─────────────────────────────────────────────────────────
 *  The Spring MVC application must be RUNNING on port 8080 BEFORE this test.
 *  Start it with run.bat (Windows) or run.sh (Mac/Linux), then run:
 *
 *      mvn gatling:test -Dgatling.simulationClass=com.example.gatling.EmployeeFormSimulation
 *
 * ─── Correct API endpoint URLs ─────────────────────────────────────────────
 *  Register user:   POST http://localhost:8080/SpringMvcHelloWorld/api/auth/register
 *  Login (JWT):     POST http://localhost:8080/SpringMvcHelloWorld/api/auth/login
 *  Add employee:    POST http://localhost:8080/SpringMvcHelloWorld/employee/api/employees
 *  List employees:  GET  http://localhost:8080/SpringMvcHelloWorld/employee/api/employees
 *
 * ─── Login payload (AuthController requires "email" NOT "username") ─────────
 *  { "email": "...", "password": "..." }
 *
 * ─── Success response shape (EmployeeController wraps in envelope) ──────────
 *  { "status": "success", "employee": { "id": 1, "name": "...", ... } }
 * ────────────────────────────────────────────────────────────────────────────
 */
public class EmployeeFormSimulation extends Simulation {

    // ── HTTP base configuration ─────────────────────────────────────────────
    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080/SpringMvcHelloWorld")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling/EmployeeFormSimulation");

    // ── Employee data feeder ────────────────────────────────────────────────
    // listFeeder cycles through these rows in round-robin order.
    // Each virtual user picks the next row from this list.
    private final FeederBuilder<Object> employeeFeeder = listFeeder(Arrays.asList(
            Map.of("empName", "Abiral Khanal",  "empEmail", "abiral@example.com",  "empPhone", "1234567890", "empPosition", "Developer"),
            Map.of("empName", "Jane Smith",      "empEmail", "jane@example.com",    "empPhone", "9876543210", "empPosition", "Manager"),
            Map.of("empName", "Bob Johnson",     "empEmail", "bob@example.com",     "empPhone", "5551234567", "empPosition", "Designer"),
            Map.of("empName", "Alice Williams",  "empEmail", "alice@example.com",   "empPhone", "5559876543", "empPosition", "Tester"),
            Map.of("empName", "Charlie Brown",   "empEmail", "charlie@example.com", "empPhone", "5551112222", "empPosition", "DevOps"),
            Map.of("empName", "Diana Prince",    "empEmail", "diana@example.com",   "empPhone", "5553334444", "empPosition", "Analyst"),
            Map.of("empName", "Evan Davis",      "empEmail", "evan@example.com",    "empPhone", "5555556666", "empPosition", "Architect"),
            Map.of("empName", "Fiona Green",     "empEmail", "fiona@example.com",   "empPhone", "5557778888", "empPosition", "Intern"),
            Map.of("empName", "George Harris",   "empEmail", "george@example.com",  "empPhone", "5559990000", "empPosition", "Lead"),
            Map.of("empName", "Hannah Lee",      "empEmail", "hannah@example.com",  "empPhone", "5551010101", "empPosition", "Support")
    )).circular(); // circular = never runs out of data

    // ── Scenario definition ─────────────────────────────────────────────────
    private final ScenarioBuilder registerEmployeeScenario = scenario("Register Employee")

            // ── Step 1: Register test user ─────────────────────────────────
            // POST /api/auth/register
            // Accept 200 (registered) OR 400 (already exists from previous run) — both are OK
            .exec(
                http("Register Test User")
                    .post("/api/auth/register")
                    .body(StringBody(
                        "{\"username\":\"gatlinguser\"," +
                        "\"email\":\"gatling@example.com\"," +
                        "\"password\":\"gatlingpass123\"}"
                    ))
                    .check(status().in(200, 400))
            )

            // ── Step 2: Login — get JWT token ──────────────────────────────
            // POST /api/auth/login
            // IMPORTANT: AuthController.login() reads "email" field, NOT "username"
            // Saves the token from response body: { "status": "success", "token": "..." }
            .exec(
                http("Login — Get JWT Token")
                    .post("/api/auth/login")
                    .body(StringBody(
                        "{\"email\":\"gatling@example.com\"," +
                        "\"password\":\"gatlingpass123\"}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.token").saveAs("jwtToken"))
            )

            // ── Step 3: POST employee using JWT ───────────────────────────
            // Feeder injects: empName, empEmail, empPhone, empPosition
            // POST /employee/api/employees  (NOT /api/employees — that path does not exist)
            // Expected response: { "status": "success", "employee": { "id": ..., "name": ... } }
            .feed(employeeFeeder)
            .exec(
                http("Submit Employee Form")
                    .post("/employee/api/employees")
                    .header("Authorization", "Bearer #{jwtToken}")
                    .body(StringBody(
                        "{" +
                        "\"name\":\"#{empName}\"," +
                        "\"email\":\"#{empEmail}\"," +
                        "\"contactNumber\":\"#{empPhone}\"," +
                        "\"position\":\"#{empPosition}\"" +
                        "}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.status").is("success"))
                    .check(jsonPath("$.employee.name").exists())
            );

    // ── Load profile & assertions ───────────────────────────────────────────
    {
        setUp(
                registerEmployeeScenario.injectOpen(
                        rampUsers(10).during(10)  // Ramp 10 virtual users over 10 seconds
                )
        )
        .protocols(httpProtocol)
        .assertions(
                global().responseTime().max().lt(5000),         // No single request > 5 seconds
                global().successfulRequests().percent().gt(95.0) // At least 95% of requests succeed
        );
    }
}
