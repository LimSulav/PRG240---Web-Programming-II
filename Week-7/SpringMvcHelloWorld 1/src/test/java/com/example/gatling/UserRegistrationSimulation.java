package com.example.gatling;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.util.Arrays;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Gatling load test for User Registration and Login.
 *
 * Each virtual user:
 *  1. Registers via POST /api/users
 *  2. Logs in via POST /api/auth/login
 *  3. Fetches the user list via GET /api/users
 *
 * Run with: mvn gatling:test
 * Reports: target/gatling/userregistrationsimulation-[timestamp]/index.html
 */
public class UserRegistrationSimulation extends Simulation {

    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080/SpringMvcHelloWorld")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling/UserRegistrationSimulation");

    private final FeederBuilder<Object> userFeeder = listFeeder(Arrays.asList(
            Map.of("userFullName","Priya Sharma",    "userEmail","priya@example.com",    "userPhone","9800000001","userPassword","pass001"),
            Map.of("userFullName","Rajan Thapa",     "userEmail","rajan@example.com",    "userPhone","9800000002","userPassword","pass002"),
            Map.of("userFullName","Sita Rai",        "userEmail","sita@example.com",     "userPhone","9800000003","userPassword","pass003"),
            Map.of("userFullName","Bikash Gurung",   "userEmail","bikash@example.com",   "userPhone","9800000004","userPassword","pass004"),
            Map.of("userFullName","Anita Tamang",    "userEmail","anita@example.com",    "userPhone","9800000005","userPassword","pass005"),
            Map.of("userFullName","Dipesh Magar",    "userEmail","dipesh@example.com",   "userPhone","9800000006","userPassword","pass006"),
            Map.of("userFullName","Kopila Shrestha", "userEmail","kopila@example.com",   "userPhone","9800000007","userPassword","pass007"),
            Map.of("userFullName","Nabin Karki",     "userEmail","nabin@example.com",    "userPhone","9800000008","userPassword","pass008"),
            Map.of("userFullName","Sunita Basnet",   "userEmail","sunita@example.com",   "userPhone","9800000009","userPassword","pass009"),
            Map.of("userFullName","Roshan Bhandari", "userEmail","roshan@example.com",   "userPhone","9800000010","userPassword","pass010")
    )).circular();

    private final ScenarioBuilder registerUserScenario = scenario("Register User")

            .feed(userFeeder)
            .exec(
                http("Register User")
                    .post("/api/users")
                    .body(StringBody(
                        "{\"fullName\":\"#{userFullName}\"," +
                        "\"email\":\"#{userEmail}\"," +
                        "\"phone\":\"#{userPhone}\"," +
                        "\"password\":\"#{userPassword}\"}"
                    ))
                    .check(status().in(200, 400))
            )

            .exec(
                http("Login")
                    .post("/api/auth/login")
                    .body(StringBody(
                        "{\"email\":\"#{userEmail}\"," +
                        "\"password\":\"#{userPassword}\"}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.status").is("success"))
                    .check(jsonPath("$.token").saveAs("jwtToken"))
            )

            .exec(
                http("Get All Users")
                    .get("/api/users")
                    .check(status().is(200))
            );

    {
        setUp(
                registerUserScenario.injectOpen(
                        rampUsers(10).during(10)
                )
        )
        .protocols(httpProtocol)
        .assertions(
                global().responseTime().max().lt(5000),
                global().successfulRequests().percent().gt(95.0)
        );
    }
}
