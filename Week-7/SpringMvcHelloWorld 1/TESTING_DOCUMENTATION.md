# Week 3 — Testing the Employee Registration Form

This document explains the three types of testing implemented for the Employee registration
form in our Spring MVC application: **JUnit** (unit testing), **Cucumber/Postman** (BDD /
client-side testing), and **Gatling** (performance / load testing).

---

## Table of Contents

1. [Overview of Testing Types](#1-overview-of-testing-types)
2. [Project Structure](#2-project-structure)
3. [Dependencies Added](#3-dependencies-added)
4. [Part 1 — JUnit Test (Unit Testing)](#4-part-1--junit-test-unit-testing)
5. [Part 2 — Cucumber Test (BDD / Client-Side Testing)](#5-part-2--cucumber-test-bdd--client-side-testing)
6. [Part 3 — Gatling Test (Performance / Load Testing)](#6-part-3--gatling-test-performance--load-testing)
7. [How to Run the Tests](#7-how-to-run-the-tests)
8. [Test Results](#8-test-results)
9. [Key Terminology Glossary](#9-key-terminology-glossary)
10. [Discoveries and Experiences](#10-discoveries-and-experiences)

---

## 1. Overview of Testing Types

Testing is the practice of verifying that software behaves as expected. There are many levels
of testing. In this week's task, we implemented three:

| Type | Tool | What It Tests | Server Needed? |
|------|------|---------------|----------------|
| **Unit Test** | JUnit 5 | Individual Java classes in isolation (the Employee model's validation rules) | No |
| **BDD / Client-Side Test** | Cucumber (+ Postman alternative) | The full HTTP workflow from the client's perspective — sending form data and checking responses | Yes |
| **Performance Test** | Gatling | How the application performs under load — response times and success rates with multiple concurrent users | Yes |

### Why Three Types?

- **JUnit** catches bugs at the smallest level — does one class work correctly?
- **Cucumber** catches integration bugs — does the form-to-API-to-database pipeline work end-to-end?
- **Gatling** catches performance problems — does the system hold up when 10 (or 100 or 1000) users hit it at the same time?

Together, they form a **testing pyramid**: many fast unit tests at the base, fewer integration
tests in the middle, and a few performance/end-to-end tests at the top.

---

## 2. Project Structure

Below is where each test file lives in the project:

```
src/
  test/
    java/
      com/example/
        model/
          EmployeeValidationTest.java       <-- JUnit unit test
        cucumber/
          EmployeeFormStepDefinitions.java   <-- Cucumber step definitions (Java code)
          RunCucumberTest.java               <-- Cucumber test runner
        gatling/
          EmployeeFormSimulation.java        <-- Gatling performance simulation
    resources/
      features/
        employee_form.feature               <-- Cucumber feature file (Gherkin)
```

---

## 3. Dependencies Added

All test dependencies were added to `pom.xml` with `<scope>test</scope>`, meaning they are
only available during testing and are NOT included in the final WAR file deployed to Tomcat.

### 3.1 JUnit 5

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
</dependency>
```

- **What it is:** JUnit 5 (also called JUnit Jupiter) is the most widely used unit testing
  framework for Java. It provides annotations like `@Test`, `@BeforeAll`, `@DisplayName`
  and assertion methods like `assertTrue()`, `assertEquals()`.
- **Why we need it:** To write and run individual test methods that verify the Employee
  model's validation annotations work correctly.

### 3.2 Spring Test

```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-test</artifactId>
    <version>6.2.10</version>
    <scope>test</scope>
</dependency>
```

- **What it is:** Spring's testing support library. Provides utilities like `MockMvc` for
  testing Spring MVC controllers without starting a real server.
- **Why we need it:** Provides test infrastructure for Spring-based applications.

### 3.3 Cucumber

```xml
<!-- Cucumber core library for Java -->
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-java</artifactId>
    <version>7.15.0</version>
    <scope>test</scope>
</dependency>

<!-- Engine that lets Cucumber run on JUnit Platform -->
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-junit-platform-engine</artifactId>
    <version>7.15.0</version>
    <scope>test</scope>
</dependency>

<!-- JUnit Platform Suite — allows @Suite annotation to discover Cucumber tests -->
<dependency>
    <groupId>org.junit.platform</groupId>
    <artifactId>junit-platform-suite</artifactId>
    <version>1.10.2</version>
    <scope>test</scope>
</dependency>
```

- **What it is:** Cucumber is a Behavior-Driven Development (BDD) testing framework.
  Tests are written in plain English (Gherkin language) and mapped to Java code.
- **Why we need three JARs:**
  - `cucumber-java` — the core: annotations like `@Given`, `@When`, `@Then`
  - `cucumber-junit-platform-engine` — the bridge that lets Maven's test runner discover
    and execute Cucumber scenarios
  - `junit-platform-suite` — provides `@Suite` to group and run all feature files together

### 3.4 Gatling

```xml
<dependency>
    <groupId>io.gatling.highcharts</groupId>
    <artifactId>gatling-charts-highcharts</artifactId>
    <version>3.10.5</version>
    <scope>test</scope>
</dependency>
```

- **What it is:** Gatling is a performance/load testing tool that simulates multiple
  concurrent users hitting your application. It generates detailed HTML reports with
  response time charts.
- **Why "highcharts":** This artifact includes the Gatling core plus the Highcharts
  charting library for generating visual HTML reports.

### 3.5 Maven Plugins

```xml
<!-- Runs JUnit and Cucumber tests via 'mvn test' -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <excludes>
            <!-- Cucumber and Gatling tests need the server running,
                 so they are excluded from 'mvn test' / 'mvn package' -->
            <exclude>**/cucumber/**</exclude>
            <exclude>**/gatling/**</exclude>
        </excludes>
    </configuration>
</plugin>

<!-- Runs Gatling simulations via 'mvn gatling:test' -->
<plugin>
    <groupId>io.gatling</groupId>
    <artifactId>gatling-maven-plugin</artifactId>
    <version>4.8.2</version>
</plugin>
```

- **Surefire Plugin:** Maven's default test runner. It finds classes ending in `Test` or
  `Tests` and runs them. We excluded the `cucumber/` and `gatling/` packages because those
  tests need the Tomcat server running — they would fail during a normal `mvn package` build.
- **Gatling Plugin:** Provides the `mvn gatling:test` command to run Gatling simulations.

---

## 4. Part 1 — JUnit Test (Unit Testing)

### 4.1 What is JUnit?

**JUnit** is a unit testing framework for Java. A "unit test" tests the smallest piece of
code in isolation — typically a single class or method — without needing a database, web
server, or any external systems running.

### 4.2 What Are We Testing?

We are testing the **validation annotations** on the `Employee` model class:

```java
// From src/main/java/com/example/model/Employee.java
public class Employee {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Contact number must be exactly 10 digits")
    private String contactNumber;

    @NotBlank(message = "Position is required")
    private String position;
}
```

These annotations come from the **Jakarta Bean Validation API** (implemented by Hibernate
Validator). When the user submits the form, Spring checks these rules automatically using
`@Valid` in the controller. Our JUnit test verifies these same rules work correctly
**without** starting Spring or the server.

### 4.3 The Test File Explained

**File:** `src/test/java/com/example/model/EmployeeValidationTest.java`

```java
class EmployeeValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
```

**Key concepts:**

- **`@BeforeAll`** — A JUnit annotation that marks a method to run once before all tests in
  the class. Here we create a `Validator` object that we reuse in every test.
- **`Validator`** — An object from the Jakarta Validation API that can check any object's
  validation annotations and return a set of violations (errors).
- **`ValidatorFactory`** — A factory that creates `Validator` instances. The
  `buildDefaultValidatorFactory()` method automatically finds and uses Hibernate Validator
  (because it's on our classpath).

#### Test 1: Valid Employee (Happy Path)

```java
@Test
@DisplayName("Valid employee should have no validation errors")
void validEmployee_shouldHaveNoViolations() {
    Employee employee = new Employee("Abiral Khanal", "abiral@example.com", "1234567890", "Developer");
    Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
    assertTrue(violations.isEmpty(), "A valid employee should produce no violations");
}
```

- **`@Test`** — Marks this method as a test case. JUnit will run it automatically.
- **`@DisplayName`** — A human-readable name for the test, shown in test reports instead of
  the method name.
- **`validator.validate(employee)`** — Checks all validation annotations on the Employee
  object and returns a `Set` of violations. If everything is valid, the set is empty.
- **`assertTrue(violations.isEmpty(), ...)`** — An assertion. If the condition is false, the
  test fails with the given message.
- **`ConstraintViolation<Employee>`** — Represents a single validation error. Contains the
  field name, the message, and the invalid value.

#### Test 2: Blank Name

```java
@Test
@DisplayName("Blank name should produce validation error")
void blankName_shouldFailValidation() {
    Employee employee = new Employee("", "abiral@example.com", "1234567890", "Developer");
    Set<ConstraintViolation<Employee>> violations = validator.validate(employee);

    assertFalse(violations.isEmpty(), "Blank name should produce violations");
    assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
            "Should have a violation on the 'name' field");
}
```

- **`assertFalse(violations.isEmpty(), ...)`** — The opposite of assertTrue. We expect
  violations to exist (the set should NOT be empty).
- **`violations.stream().anyMatch(...)`** — Java Streams API. Loops through all violations
  and checks if ANY of them are about the "name" field.
- **`v.getPropertyPath()`** — Returns the field path that failed validation (e.g., "name",
  "email", "contactNumber").

#### Test 3: Invalid Email Format

```java
void invalidEmail_shouldFailValidation() {
    Employee employee = new Employee("Abiral Khanal", "not-an-email", "1234567890", "Developer");
    // ...checks that the "email" field has a violation...
}
```

The `@Email` annotation on the Employee model rejects strings that are not valid email
addresses. "not-an-email" has no `@` symbol, so it fails.

#### Test 4: Short Contact Number

```java
void shortContactNumber_shouldFailValidation() {
    Employee employee = new Employee("Abiral Khanal", "abiral@example.com", "12345", "Developer");
    // ...checks that the "contactNumber" field has a violation...
}
```

The `@Pattern(regexp = "^\\d{10}$")` annotation requires exactly 10 digits. "12345" is only
5 digits, so it fails.

#### Test 5: Letters in Contact Number

```java
void lettersInContactNumber_shouldFailValidation() {
    Employee employee = new Employee("Abiral Khanal", "abiral@example.com", "123abc7890", "Developer");
    // ...checks that the "contactNumber" field has a violation...
}
```

The regex `^\\d{10}$` only allows digits (`\\d`). Letters cause a violation.

#### Test 6: All Fields Blank

```java
void allFieldsBlank_shouldProduceMultipleViolations() {
    Employee employee = new Employee("", "", "", "");
    Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
    assertTrue(violations.size() >= 4, ...);
}
```

When every field is blank, we expect at least 4 violations — one `@NotBlank` failure per
field, plus additional violations for `@Email` and `@Pattern` on those fields.

### 4.4 Full List of Tests (10 Total)

| # | Test Name | What It Checks | Expected Result |
|---|-----------|---------------|-----------------|
| 1 | `validEmployee_shouldHaveNoViolations` | All fields valid | 0 violations |
| 2 | `blankName_shouldFailValidation` | Name is `""` | Violation on "name" |
| 3 | `nullName_shouldFailValidation` | Name is `null` | Violation on "name" |
| 4 | `blankEmail_shouldFailValidation` | Email is `""` | Violation on "email" |
| 5 | `invalidEmail_shouldFailValidation` | Email is `"not-an-email"` | Violation on "email" |
| 6 | `blankContactNumber_shouldFailValidation` | Contact is `""` | Violation on "contactNumber" |
| 7 | `shortContactNumber_shouldFailValidation` | Contact is `"12345"` (5 digits) | Violation on "contactNumber" |
| 8 | `lettersInContactNumber_shouldFailValidation` | Contact is `"123abc7890"` | Violation on "contactNumber" |
| 9 | `blankPosition_shouldFailValidation` | Position is `""` | Violation on "position" |
| 10 | `allFieldsBlank_shouldProduceMultipleViolations` | All fields `""` | 4+ violations |

---

## 5. Part 2 — Cucumber Test (BDD / Client-Side Testing)

### 5.1 What is Cucumber?

**Cucumber** is a BDD (Behavior-Driven Development) testing framework. BDD is a testing
approach where tests are written in **plain English** so that non-developers (managers,
testers, business analysts) can read and understand what is being tested.

Cucumber uses a language called **Gherkin** to write test scenarios. Each Gherkin scenario
is mapped to Java code called **step definitions** that execute the actual test logic.

### 5.2 What is Postman?

**Postman** is a GUI tool for sending HTTP requests to APIs. It serves a similar purpose to
our Cucumber tests — both act as API clients that:
1. Build an HTTP request (URL, method, headers, body)
2. Send it to the server
3. Check the response (status code, body)

Our Cucumber tests do the same thing programmatically using Java's `HttpClient`. You could
replicate every Cucumber scenario in Postman by creating equivalent requests manually.

### 5.3 How Cucumber Works — The Two-File System

Cucumber tests have two parts:

```
Feature File (.feature)     -->     Step Definitions (.java)
Written in Gherkin                  Written in Java
"Human-readable test"               "Machine-executable code"
```

Each line in the feature file (e.g., `Given the API is available`) maps to a Java method
annotated with the matching keyword (e.g., `@Given("the API is available")`).

### 5.4 The Feature File Explained

**File:** `src/test/resources/features/employee_form.feature`

```gherkin
Feature: Employee Registration Form
  As a user of the Employee management system
  I want to fill in the Employee registration form
  So that I can register new employees in the system
```

**Gherkin Keywords:**

- **`Feature:`** — A high-level description of what this file tests. The three lines below
  it (`As a...`, `I want to...`, `So that...`) are the "user story" — a standard format for
  describing a requirement from the user's perspective.

```gherkin
  Scenario: Successfully register a new employee with valid data
    Given the employee registration API is available
    When I fill in the employee form with the following data:
      | name           | email                | contactNumber | position  |
      | Abiral Khanal  | abiral@example.com   | 1234567890    | Developer |
    Then the employee should be registered successfully
    And the response should contain the employee name "Abiral Khanal"
```

- **`Scenario:`** — A single test case. Each scenario is independent.
- **`Given`** — The precondition. What must be true before the action. Here: the API must
  be running and reachable.
- **`When`** — The action being tested. Here: submitting the employee form with specific data.
- **`Then`** — The expected outcome. Here: the registration should succeed.
- **`And`** — Continues the previous keyword (another `Then` condition). Here: the response
  should contain the correct employee name.
- **Data Table** (`| name | email | ...`) — A table of input data passed to the step
  definition. Cucumber converts this into a Java `DataTable` object.

#### All Five Scenarios

| # | Scenario | Purpose |
|---|----------|---------|
| 1 | Successfully register with valid data | Happy path — all fields correct |
| 2 | Fail with missing name | Validation — blank name is rejected |
| 3 | Fail with invalid email | Validation — malformed email is rejected |
| 4 | Fail with invalid contact number | Validation — short contact number is rejected |
| 5 | Register multiple employees sequentially | Workflow — two employees in a row both succeed |

### 5.5 The Step Definitions Explained

**File:** `src/test/java/com/example/cucumber/EmployeeFormStepDefinitions.java`

This file contains the Java code that executes when each Gherkin step runs.

#### Setup — Authentication

```java
private static final String BASE_URL = "http://localhost:8080/SpringMvcHelloWorld";
private static final String TEST_USERNAME = "testuser";
private static final String TEST_PASSWORD = "testpass123";

private final HttpClient httpClient = HttpClient.newHttpClient();
private final ObjectMapper objectMapper = new ObjectMapper();

private String jwtToken;
```

**Key terms:**

- **`HttpClient`** — Java's built-in HTTP client (since Java 11). Sends HTTP requests just
  like a browser or Postman. We use it to simulate the client side of the form submission.
- **`ObjectMapper`** — A Jackson library class that converts between Java objects and JSON
  strings. `writeValueAsString()` converts Java Map to JSON, `readValue()` converts JSON
  back to a Map.
- **`jwtToken`** — Our API endpoints are protected by JWT authentication. Before we can
  submit employee forms, we need to login and get a token.

#### The `@Before` Hook

```java
@Before
public void setUp() throws IOException, InterruptedException {
    if (jwtToken != null) return;  // Only authenticate once

    // Step 1: Sign up a test user
    String signupPayload = String.format(
            "username=%s&password=%s&email=%s", TEST_USERNAME, TEST_PASSWORD, TEST_EMAIL);
    HttpRequest signupRequest = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/signup"))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(signupPayload))
            .build();
    httpClient.send(signupRequest, HttpResponse.BodyHandlers.ofString());

    // Step 2: Login via the API to get a JWT token
    String loginPayload = objectMapper.writeValueAsString(
            Map.of("username", TEST_USERNAME, "password", TEST_PASSWORD));
    HttpRequest loginRequest = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/api/auth/login"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(loginPayload))
            .build();
    HttpResponse<String> loginResponse = httpClient.send(loginRequest, HttpResponse.BodyHandlers.ofString());

    Map<String, Object> loginBody = objectMapper.readValue(loginResponse.body(), ...);
    jwtToken = (String) loginBody.get("token");
}
```

- **`@Before`** — A Cucumber hook (not JUnit's `@BeforeEach`). Runs before EACH scenario.
  We check `if (jwtToken != null) return;` to only authenticate once.
- **Sign up flow:** We POST to `/signup` with form-encoded data to create a test user
  account. If the user already exists from a previous run, the server just returns an error
  which we ignore.
- **Login flow:** We POST JSON to `/api/auth/login` to get a JWT token. The server returns
  `{"status": "success", "token": "eyJhbG..."}`.
- **JWT Token:** Stored in `jwtToken` field and sent with every subsequent request in the
  `Authorization: Bearer <token>` header.

#### The `@When` Step — Filling the Form

```java
@When("I fill in the employee form with the following data:")
public void iFillInTheEmployeeFormWithTheFollowingData(DataTable dataTable)
        throws IOException, InterruptedException {

    Map<String, String> formData = dataTable.asMaps().get(0);

    java.util.HashMap<String, String> payload = new java.util.HashMap<>();
    payload.put("name", formData.getOrDefault("name", ""));
    payload.put("email", formData.getOrDefault("email", ""));
    payload.put("contactNumber", formData.getOrDefault("contactNumber", ""));
    payload.put("position", formData.getOrDefault("position", ""));

    String jsonPayload = objectMapper.writeValueAsString(payload);

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/api/employees"))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + jwtToken)
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();

    lastResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    lastResponseBody = objectMapper.readValue(lastResponse.body(), ...);
}
```

- **`DataTable`** — Cucumber's representation of the data table from the feature file.
  `asMaps()` converts it to a list of maps, where each map is one row with column headers
  as keys.
- **`HashMap` instead of `Map.of()`** — We use `HashMap` because `Map.of()` throws a
  `NullPointerException` if any value is null. When testing blank fields (like an empty
  name), the value from the feature table can be null.
- **`Authorization: Bearer <token>`** — The JWT token is sent in the HTTP `Authorization`
  header using the Bearer scheme. This is the same header that the JavaScript in the
  browser form sends.

#### The `@Then` Steps — Checking Results

```java
@Then("the employee should be registered successfully")
public void theEmployeeShouldBeRegisteredSuccessfully() {
    assertEquals(200, lastResponse.statusCode(), ...);
    assertEquals("success", lastResponseBody.get("status"));
}

@Then("the registration should fail with validation errors")
public void theRegistrationShouldFailWithValidationErrors() {
    assertEquals(400, lastResponse.statusCode(), ...);
    assertEquals("error", lastResponseBody.get("status"));
}
```

- **HTTP 200** = success, **HTTP 400** = bad request (validation error).
- The response body contains `{"status": "success", ...}` or `{"status": "error", "errors": {...}}`.

### 5.6 The Test Runner

**File:** `src/test/java/com/example/cucumber/RunCucumberTest.java`

```java
@Suite
@IncludeEngines("cucumber")
@SelectPackages("com.example.cucumber")
@ConfigurationParameter(key = FEATURES_PROPERTY_NAME, value = "src/test/resources/features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.cucumber")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
public class RunCucumberTest {
}
```

- **`@Suite`** — Tells JUnit Platform this class groups multiple tests together.
- **`@IncludeEngines("cucumber")`** — Tells JUnit to use the Cucumber engine to discover
  and run tests.
- **`FEATURES_PROPERTY_NAME`** — Path to the `.feature` files.
- **`GLUE_PROPERTY_NAME`** — Java package where step definition classes live. "Glue" is
  Cucumber's term for the code that connects (glues) Gherkin steps to Java methods.
- **`PLUGIN_PROPERTY_NAME`** — Output format. `"pretty"` prints readable step-by-step
  output to the console.

### 5.7 How This Compares to Postman

The Cucumber test is doing the exact same thing you would do manually in Postman:

| Postman Action | Cucumber Equivalent |
|---------------|---------------------|
| Create a new POST request | `HttpRequest.newBuilder().POST(...)` |
| Set URL to `http://localhost:8080/SpringMvcHelloWorld/api/employees` | `.uri(URI.create(BASE_URL + "/api/employees"))` |
| Set header `Content-Type: application/json` | `.header("Content-Type", "application/json")` |
| Set header `Authorization: Bearer eyJhb...` | `.header("Authorization", "Bearer " + jwtToken)` |
| Paste JSON body `{"name": "Abiral", ...}` | `.body(StringBody(jsonPayload))` |
| Click "Send" | `httpClient.send(request, ...)` |
| Check status is 200 | `assertEquals(200, lastResponse.statusCode())` |
| Check response body has `"status": "success"` | `assertEquals("success", lastResponseBody.get("status"))` |

The advantage of Cucumber over Postman: Cucumber tests are **automated** and **repeatable**.
They run every time you build the project, catching regressions automatically.

---

## 6. Part 3 — Gatling Test (Performance / Load Testing)

### 6.1 What is Gatling?

**Gatling** is a performance testing tool that simulates many users accessing your
application at the same time. It answers questions like:

- How fast does my API respond under load?
- What happens when 10 users submit the form simultaneously?
- Does the response time stay acceptable or does it degrade?
- What percentage of requests succeed under pressure?

Unlike JUnit (which tests correctness) and Cucumber (which tests behavior), Gatling tests
**performance** — speed and reliability under stress.

### 6.2 Key Gatling Concepts

Before looking at the code, here are the Gatling terms you need to know:

- **Simulation** — A complete load test scenario. One Java class that extends `Simulation`.
- **Scenario** — A sequence of HTTP requests that one virtual user executes (like a
  scripted user journey: sign up, login, submit form).
- **Virtual User (VU)** — A simulated user. Gatling creates multiple VUs that execute the
  scenario concurrently. Each VU is like having a separate browser/Postman client.
- **Feeder** — A data source that provides different values to each virtual user. Without a
  feeder, all VUs would submit the same data.
- **Injection Profile** — How users are added over time.
  `rampUsers(10).during(10)` means: start 10 users, spacing them evenly over 10 seconds
  (1 new user per second).
- **Assertions** — Pass/fail criteria. Example: "all response times must be under 5 seconds."
- **Check** — Validates the HTTP response within the scenario (status code, JSON fields).

### 6.3 The Simulation File Explained

**File:** `src/test/java/com/example/gatling/EmployeeFormSimulation.java`

#### Predefined Employee Data

```java
private static final String[][] EMPLOYEE_DATA = {
    {"Abiral Khanal",  "abiral@example.com",  "1234567890", "Developer"},
    {"Jane Smith",     "jane@example.com",    "9876543210", "Manager"},
    {"Bob Johnson",    "bob@example.com",     "5551234567", "Designer"},
    // ... 7 more rows ...
};
```

This is the predefined test data. Each virtual user picks one row. With 10 users and 10
rows, each user gets a unique employee to submit.

#### HTTP Protocol Configuration

```java
HttpProtocolBuilder httpProtocol = http
    .baseUrl("http://localhost:8080/SpringMvcHelloWorld")
    .acceptHeader("application/json")
    .contentTypeHeader("application/json");
```

- **`baseUrl`** — All request URLs are relative to this base. `.post("/api/employees")`
  becomes `http://localhost:8080/SpringMvcHelloWorld/api/employees`.
- **`acceptHeader`** — Tells the server we want JSON responses.
- **`contentTypeHeader`** — Tells the server we are sending JSON.

#### The Feeder

```java
Iterator<Map<String, Object>> employeeFeeder = new Iterator<>() {
    private int index = 0;

    @Override
    public boolean hasNext() { return true; }

    @Override
    public Map<String, Object> next() {
        String[] row = EMPLOYEE_DATA[index % EMPLOYEE_DATA.length];
        index++;
        return Map.of(
            "name", row[0],
            "email", row[1],
            "contactNumber", row[2],
            "position", row[3]
        );
    }
};
```

- **`Iterator<Map<String, Object>>`** — Gatling's feeder interface. Each call to `next()`
  returns a map of key-value pairs that become available as session variables.
- **`index % EMPLOYEE_DATA.length`** — The modulo operator makes the data cycle. If there
  are 10 rows and 20 users, user 11 gets row 1 again.
- **`hasNext()` returns `true`** — The feeder never runs out. This is intentional: Gatling
  feeders must always have more data than users.

#### The Scenario

```java
ScenarioBuilder registerEmployeeScenario = scenario("Register Employee")
    // Step 1: Sign up
    .exec(
        http("Sign Up Test User")
            .post("/signup")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .body(StringBody("username=gatlinguser&password=gatlingpass123&email=gatling@example.com"))
            .check(status().in(200, 302))
    )
    // Step 2: Login to get JWT
    .exec(
        http("Login to Get JWT")
            .post("/api/auth/login")
            .body(StringBody("{\"username\":\"gatlinguser\",\"password\":\"gatlingpass123\"}"))
            .check(status().is(200))
            .check(jsonPath("$.token").saveAs("jwtToken"))
    )
    // Step 3: Submit employee form
    .feed(employeeFeeder)
    .exec(
        http("Submit Employee Form")
            .post("/api/employees")
            .header("Authorization", "Bearer #{jwtToken}")
            .body(StringBody(
                "{\"name\":\"#{name}\",\"email\":\"#{email}\"," +
                "\"contactNumber\":\"#{contactNumber}\",\"position\":\"#{position}\"}"
            ))
            .check(status().is(200))
            .check(jsonPath("$.status").is("success"))
    );
```

**Step-by-step:**

1. **Sign Up** — Each virtual user signs up. If the user already exists, the server returns
   200 (with an error page) or 302 (redirect). Both are acceptable: `status().in(200, 302)`.

2. **Login** — Each VU logs in via the REST API. The `jsonPath("$.token").saveAs("jwtToken")`
   check extracts the JWT token from the JSON response and stores it in the Gatling session
   as a variable named `jwtToken`.

3. **Submit Form** — Uses `#{jwtToken}` to insert the saved token and `#{name}`, `#{email}`,
   etc. to insert the feeder data. The `#{}` syntax is Gatling's Expression Language for
   accessing session variables.

**Key Gatling-specific syntax:**

- **`http("Request Name")`** — Names the request. This name appears in the report.
- **`.post("/path")`** — Sends a POST request.
- **`.body(StringBody(...))`** — Sets the request body.
- **`.check(status().is(200))`** — Verifies the response status code is 200.
- **`.check(jsonPath("$.token").saveAs("jwtToken"))`** — Extracts a value from the JSON
  response using JSONPath and saves it as a session variable.
- **`.feed(employeeFeeder)`** — Injects the next row of feeder data into the virtual user's
  session.
- **`#{variableName}`** — Gatling Expression Language. Replaced with the actual value from
  the session at runtime.

#### Load Profile and Assertions

```java
{
    setUp(
        registerEmployeeScenario.injectOpen(
            rampUsers(10).during(10)
        )
    ).protocols(httpProtocol)
     .assertions(
         global().responseTime().max().lt(5000),
         global().successfulRequests().percent().gt(95.0)
     );
}
```

- **`setUp(...)`** — Configures how the simulation runs.
- **`injectOpen(rampUsers(10).during(10))`** — The injection profile:
  - `rampUsers(10)` — Create 10 virtual users total.
  - `.during(10)` — Spread them over 10 seconds (1 new user per second).
  - `Open` model means new users start regardless of whether previous ones finished.
- **Assertions** — These are pass/fail criteria for the entire simulation:
  - `global().responseTime().max().lt(5000)` — The maximum response time across ALL
    requests must be less than 5000ms (5 seconds).
  - `global().successfulRequests().percent().gt(95.0)` — More than 95% of all requests
    must succeed (HTTP 2xx status).

### 6.4 Understanding the Gatling Report

After running, Gatling generates an HTML report in `target/gatling/`. The report includes:

```
================================================================================
---- Global Information --------------------------------------------------------
> request count                                         31 (OK=31     KO=0     )
> min response time                                      8 (OK=8      KO=-     )
> max response time                                    519 (OK=519    KO=-     )
> mean response time                                   256 (OK=256    KO=-     )
> std deviation                                         67 (OK=67     KO=-     )
> response time 50th percentile                        252 (OK=252    KO=-     )
> response time 75th percentile                        259 (OK=259    KO=-     )
> response time 95th percentile                        302 (OK=302    KO=-     )
> response time 99th percentile                        463 (OK=463    KO=-     )
> mean requests/sec                                    3.1 (OK=3.1    KO=-     )
================================================================================
```

**Reading the report:**

| Metric | Value | Meaning |
|--------|-------|---------|
| request count | 31 (OK=31, KO=0) | 31 total requests, all succeeded, none failed |
| min response time | 8ms | Fastest request took 8 milliseconds |
| max response time | 519ms | Slowest request took 519 milliseconds |
| mean response time | 256ms | Average across all requests |
| std deviation | 67ms | How spread out the response times are (lower = more consistent) |
| 50th percentile | 252ms | 50% of requests were faster than 252ms |
| 95th percentile | 302ms | 95% of requests were faster than 302ms |
| 99th percentile | 463ms | 99% of requests were faster than 463ms |
| mean requests/sec | 3.1 | Average throughput: 3.1 requests per second |

**OK vs KO:** OK = successful (HTTP 2xx), KO = failed (HTTP 4xx/5xx or assertion failure).

---

## 7. How to Run the Tests

### Prerequisites

- Java 17+ installed
- Maven installed
- For Cucumber and Gatling: The Tomcat server must be running (`./run.sh`)

### Commands

```bash
# ==================== 1. JUnit Tests ====================
# No server needed. Tests run entirely in-memory.
mvn test -Dtest=EmployeeValidationTest

# ==================== 2. Cucumber Tests ====================
# Start the server first:
./run.sh

# Then run Cucumber tests (the -Dsurefire.includesFile="" overrides the exclude rule):
mvn test -Dtest=RunCucumberTest -Dsurefire.includesFile=""

# ==================== 3. Gatling Test ====================
# Server must be running:
./run.sh

# Run the performance test:
mvn gatling:test -Dgatling.simulationClass=com.example.gatling.EmployeeFormSimulation

# The HTML report will be at:
# target/gatling/employeeformsimulation-<timestamp>/index.html

# ==================== Run ALL unit tests (excludes Cucumber/Gatling) ====================
mvn test

# ==================== Stop the server ====================
./run.sh stop
```

---

## 8. Test Results

### 8.1 JUnit Results

```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

All 10 validation tests passed. The Employee model correctly rejects blank names, invalid
emails, malformed contact numbers, and blank positions.

### 8.2 Cucumber Results

```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

All 5 scenarios passed:
- Valid employee registration works end-to-end
- Missing name returns HTTP 400 with error on "name" field
- Invalid email returns HTTP 400 with error on "email" field
- Invalid contact number returns HTTP 400 with error on "contactNumber" field
- Multiple sequential registrations all succeed

### 8.3 Gatling Results

```
request count: 31 (OK=31, KO=0) — 100% success rate
mean response time: 256ms
max response time: 519ms (well under 5s threshold)
Assertions: ALL PASSED
```

The application handled 10 concurrent users without any failures. All response times were
under 800ms, with 95% under 302ms.

---

## 9. Key Terminology Glossary

| Term | Definition |
|------|-----------|
| **Unit Test** | A test that checks a single class or method in isolation, without external systems (database, server, network). |
| **Integration Test** | A test that checks how multiple components work together (e.g., API endpoint to database). |
| **BDD (Behavior-Driven Development)** | A testing approach where tests are written in plain English first, then implemented in code. Focuses on the behavior users expect. |
| **Gherkin** | The plain-English language used by Cucumber. Uses keywords: Feature, Scenario, Given, When, Then, And. |
| **Step Definition** | The Java method that executes when a Gherkin step runs. Annotated with `@Given`, `@When`, `@Then`. |
| **Glue Code** | Cucumber's term for the Java classes containing step definitions. "Glues" the feature file to executable code. |
| **Feature File** | A `.feature` file written in Gherkin that describes test scenarios in plain English. |
| **Load Test** | A test that simulates many users to measure performance under stress. |
| **Virtual User (VU)** | A simulated user in a load test. Each VU executes the scenario independently. |
| **Simulation** | A Gatling test class. Defines the scenario, data, injection profile, and assertions. |
| **Feeder** | A data source in Gatling that supplies different values to each virtual user. |
| **Injection Profile** | How virtual users are added over time (e.g., ramp up 10 users over 10 seconds). |
| **Assertion (Gatling)** | A pass/fail condition for the entire simulation (e.g., max response time < 5 seconds). |
| **Check (Gatling)** | A validation applied to individual HTTP responses within a scenario (e.g., status is 200). |
| **Percentile** | A statistical measure. "95th percentile = 302ms" means 95% of requests were faster than 302ms. |
| **Throughput** | Number of requests processed per second. Higher = better performance. |
| **JWT (JSON Web Token)** | A signed token used for authentication. Our API requires a valid JWT in the `Authorization` header. |
| **Bean Validation** | The Jakarta standard for declarative validation using annotations (`@NotBlank`, `@Email`, `@Pattern`). |
| **Hibernate Validator** | The most common implementation of the Bean Validation specification. |
| **ConstraintViolation** | An object representing one validation failure. Contains the field name, the error message, and the rejected value. |
| **`@Valid`** | A Spring annotation on controller parameters that triggers Bean Validation before the method runs. |
| **Surefire Plugin** | Maven's plugin for running tests. Discovers test classes and executes them during `mvn test`. |
| **`<scope>test</scope>`** | A Maven dependency scope meaning "only use this during testing, don't include it in the final WAR file." |
| **DataTable** | A Cucumber class representing tabular data from a feature file's data table. |
| **ObjectMapper** | A Jackson class that converts Java objects to/from JSON strings. |
| **HttpClient** | Java's built-in HTTP client for sending requests programmatically (like a code-based Postman). |

---

## 10. Discoveries and Experiences

### What We Learned

1. **JUnit tests are fast and reliable** — Our 10 unit tests run in under 0.3 seconds with
   no external dependencies. They catch validation bugs immediately without needing the
   server.

2. **Cucumber bridges the gap between requirements and code** — Writing tests in Gherkin
   first forces you to think about what the user expects before writing code. The feature
   file reads like a requirements document.

3. **Gatling reveals performance characteristics** — Even with just 10 users, we learned
   that our average response time is ~256ms and the worst case is ~519ms. This baseline is
   valuable for detecting performance regressions in the future.

4. **Authentication adds complexity to testing** — Our API uses JWT authentication, so both
   Cucumber and Gatling tests had to handle the signup/login flow before testing the employee
   form. This is a real-world challenge: tests must deal with the same security requirements
   as real users.

5. **Test isolation matters** — Cucumber and Gatling tests need the server running, but
   JUnit tests do not. We configured Surefire to exclude integration tests from `mvn package`
   so the build doesn't fail when the server is down.

6. **`Map.of()` vs `HashMap`** — A subtle Java pitfall: `Map.of()` throws
   `NullPointerException` on null values. When testing blank form fields, the Cucumber
   DataTable can return null for empty cells. Using `HashMap` with `getOrDefault()` fixed this.

### Comparison of the Three Tools

| Aspect | JUnit | Cucumber | Gatling |
|--------|-------|----------|---------|
| **Purpose** | Correctness of single class | End-to-end behavior | Performance under load |
| **Speed** | Very fast (< 1 second) | Medium (3-5 seconds) | Slow (10-20 seconds) |
| **Server needed?** | No | Yes | Yes |
| **Written in** | Java only | Gherkin + Java | Java |
| **Output** | Pass/fail per test | Step-by-step console output | HTML report with charts |
| **Who reads it?** | Developers | Developers + QA + Business | DevOps + Performance team |
| **Catches** | Logic bugs | Integration bugs | Performance problems |
| **When to run** | Every build | Before deployment | Before release / periodically |
