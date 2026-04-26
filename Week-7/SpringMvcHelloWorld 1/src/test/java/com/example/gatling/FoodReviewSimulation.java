package com.example.gatling;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.util.Arrays;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * Gatling load test for the Food Review API.
 *
 * Each virtual user:
 *  1. Registers an account via POST /api/auth/register
 *  2. Logs in via POST /api/auth/login to get a JWT token
 *  3. Posts a food review via POST /api/reviews
 *  4. Reads all reviews via GET /api/reviews
 *
 * Run with: mvn gatling:test
 * Reports: target/gatling/foodreviewsimulation-[timestamp]/index.html
 */
public class FoodReviewSimulation extends Simulation {

    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080/SpringMvcHelloWorld")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("Gatling/FoodReviewSimulation");

    private final FeederBuilder<Object> reviewFeeder = listFeeder(Arrays.asList(
            Map.of("foodName","Chicken Momo",    "location","Thamel, Kathmandu",  "rating","5","reviewText","Best momos ever!"),
            Map.of("foodName","Dal Bhat",         "location","Patan, Lalitpur",    "rating","4","reviewText","Classic comfort food"),
            Map.of("foodName","Newari Thali",     "location","Bhaktapur",          "rating","5","reviewText","Authentic Newari cuisine"),
            Map.of("foodName","Buff Chhoila",     "location","Indrachowk",         "rating","4","reviewText","Spicy and tender"),
            Map.of("foodName","Sel Roti",         "location","Kirtipur",           "rating","5","reviewText","Crispy and sweet perfection"),
            Map.of("foodName","Thukpa Bowl",      "location","Boudha, Kathmandu",  "rating","4","reviewText","Warm and hearty"),
            Map.of("foodName","Bara",             "location","Asan, Kathmandu",    "rating","3","reviewText","Good but could be crisper"),
            Map.of("foodName","Chatamari",        "location","Durbar Square",      "rating","5","reviewText","The Nepali pizza is amazing"),
            Map.of("foodName","Samay Baji",       "location","Lalitpur",           "rating","4","reviewText","Perfect festival platter"),
            Map.of("foodName","Yomari",           "location","Bhaktapur Bazaar",   "rating","5","reviewText","Sweet rice flour dumplings")
    )).circular();

    private final ScenarioBuilder foodReviewScenario = scenario("Food Review Flow")

            // Step 1: Register (accept 200 or 400 if already exists)
            .exec(
                http("Register User")
                    .post("/api/auth/register")
                    .body(StringBody(
                        "{\"username\":\"gatlingfooduser\"," +
                        "\"email\":\"gatlingfood@example.com\"," +
                        "\"password\":\"gatlingfood123\"}"
                    ))
                    .check(status().in(200, 400))
            )

            // Step 2: Login — gets JWT token
            .exec(
                http("Login")
                    .post("/api/auth/login")
                    .body(StringBody(
                        "{\"email\":\"gatlingfood@example.com\"," +
                        "\"password\":\"gatlingfood123\"}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.token").saveAs("jwtToken"))
            )

            // Step 3: Post a food review using JWT
            .feed(reviewFeeder)
            .exec(
                http("Post Food Review")
                    .post("/api/reviews")
                    .header("Authorization", "Bearer #{jwtToken}")
                    .body(StringBody(
                        "{\"userId\":1," +
                        "\"reviewerName\":\"Gatling Tester\"," +
                        "\"foodName\":\"#{foodName}\"," +
                        "\"location\":\"#{location}\"," +
                        "\"rating\":#{rating}," +
                        "\"reviewText\":\"#{reviewText}\"}"
                    ))
                    .check(status().is(200))
                    .check(jsonPath("$.status").is("success"))
            )

            // Step 4: Read all reviews (public endpoint, no token needed)
            .exec(
                http("Get All Reviews")
                    .get("/api/reviews")
                    .check(status().is(200))
            );

    {
        setUp(
                foodReviewScenario.injectOpen(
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
