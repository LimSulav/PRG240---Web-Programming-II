# Spring MVC Fix Summary

## 🔴 Root Cause #1 — Context Path (ALL 404s)

### Problem
Your WAR file is named `SpringMvcHelloWorld.war`, so Tomcat deploys the app under the context path `/SpringMvcHelloWorld`. This means you **must** include that prefix in every URL.

### URLs You Must Use
| Page | Correct URL |
|------|------------|
| Index | `http://localhost:8080/SpringMvcHelloWorld/` |
| Login | `http://localhost:8080/SpringMvcHelloWorld/login` |
| User Register | `http://localhost:8080/SpringMvcHelloWorld/userregister` |
| Employee Register | `http://localhost:8080/SpringMvcHelloWorld/register` |
| Employee Register (alt) | `http://localhost:8080/SpringMvcHelloWorld/employee/register` |
| Get employees (Postman) | `http://localhost:8080/SpringMvcHelloWorld/employee/api/employees` |
| Auth login (Postman) | `http://localhost:8080/SpringMvcHelloWorld/api/auth/login` |
| Get users (Postman) | `http://localhost:8080/SpringMvcHelloWorld/api/users` |

> **If you want** `http://localhost:8080/` to work without the prefix, rename the WAR to `ROOT.war`
> by changing `<finalName>ROOT</finalName>` in pom.xml. But this is optional — the prefix approach is standard.

---

## 🔴 Root Cause #2 — Missing `-parameters` Compiler Flag (500 Error on Form Submit)

### Problem
Spring 6.x requires method parameter names to be available at runtime. Without `-parameters`, `@RequestParam String name` crashes with:
```
IllegalArgumentException: Name for argument of type [java.lang.String] not specified,
and parameter name information not available via reflection.
Ensure that the compiler uses the '-parameters' flag.
```

### Fix Applied — `pom.xml`
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.10.1</version>
    <configuration>
        <release>${java.version}</release>
        <parameters>true</parameters>   <!-- ✅ ADDED THIS LINE -->
    </configuration>
</plugin>
```

---

## 🔴 Root Cause #3 — Login Never Sets Session (Redirect Loop After Login)

### Problem
`UserController.login()` was calling `userService.login()` but **never storing the result in the HTTP session**. The `SessionAuthInterceptor` checks for `session.getAttribute("loggedInUser")`. Since it was never set, any navigation to `/employee/**` after login would immediately redirect back to `/login`, creating an infinite loop.

### Fix Applied — `UserController.java`
```java
// BEFORE (broken):
@PostMapping("/login")
public String login(User user, Model model) {
    User logged = userService.login(user.getEmail(), user.getPassword());
    if (logged == null) { ... return "login"; }
    model.addAttribute("user", logged);
    return "loginsuccess";
}

// AFTER (fixed):
@PostMapping("/login")
public String login(User user, Model model, HttpSession session) {
    User logged = userService.login(user.getEmail(), user.getPassword());
    if (logged == null) { ... return "login"; }
    session.setAttribute("loggedInUser", logged);  // ✅ ADDED
    model.addAttribute("user", logged);
    return "loginsuccess";
}
```
A `/logout` endpoint was also added that invalidates the session and redirects to `/login`.

---

## ✅ Things That Are Already Correct (Don't Touch)

- `dispatcher-servlet.xml` — valid XML, correct component scan, correct view resolver, correct interceptor config
- `EmployeeController.java` — correct `@RequestMapping("/employee")`, all `@RequestParam` already have explicit `name=` attributes (won't be affected by parameters flag bug)
- `PageController.java` — `/register` → `forward:/employee/register` is correct
- `SessionAuthInterceptor` — correctly excludes `/register`, `/login`, `/`, `/userregister`
- `JwtAuthInterceptor` — correctly protects `/employee/api/**`
- `AuthController` — `/api/auth/login` and `/api/auth/register` work correctly

---

## 🛠 Steps to Rebuild and Test

```bash
# 1. Run the build + deploy script
run.bat

# 2. Open browser — use the FULL context path:
http://localhost:8080/SpringMvcHelloWorld/

# 3. Navigation flow:
#    / → /login → /userregister → back to /login → /register → /employee/register → /employee/summary

# 4. Postman — also use full context path:
POST http://localhost:8080/SpringMvcHelloWorld/api/auth/login
{ "username": "test@example.com", "password": "password123" }
→ Get JWT token

GET http://localhost:8080/SpringMvcHelloWorld/employee/api/employees
Authorization: Bearer <your-token>
```
