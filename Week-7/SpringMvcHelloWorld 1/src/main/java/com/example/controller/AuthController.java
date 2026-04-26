package com.example.controller;

import com.example.security.JwtUtil;
import com.example.service.UserService;
import com.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for JWT-based authentication (used by Postman).
 * The JSP login flow uses UserController.login() + HttpSession instead.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {

        String username = body.get("username");
        String password = body.get("password");
        String email = body.get("email");

        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || email == null || email.isBlank()) {

            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "username, email, and password are all required");
            return ResponseEntity.badRequest().body(response);
        }

        if (password.length() < 6) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Password must be at least 6 characters");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            userService.registerUser(username, email, "N/A", password);
            String token = jwtUtil.generateToken(username);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("token", token);
            logger.info("API user registered: {}", username);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Registration failed (possibly duplicate email)");
            logger.error("API registration error", e);
            return ResponseEntity.badRequest().body(response);
        }
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        String identifier = body.get("email");
        if (identifier == null || identifier.isBlank()) {
            identifier = body.get("username");
        }

        String password = body.get("password");

        if (identifier == null || identifier.isBlank() || password == null || password.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "email/username and password are required");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userService.login(identifier, password);

        if (user == null) {
            logger.warn("API login failed for: {}", identifier);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Invalid credentials");
            return ResponseEntity.status(401).body(response);
        }

        String token = jwtUtil.generateToken(user.getFullName());
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("token", token);
        response.put("user", user.getFullName());
        logger.info("API login success for: {}", identifier);
        return ResponseEntity.ok(response);
    }
}