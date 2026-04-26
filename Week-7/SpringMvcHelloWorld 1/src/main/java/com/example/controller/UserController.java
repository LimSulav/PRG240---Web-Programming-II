package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"/", "/index"})
    public String showIndex() {
        return "index";
    }

    @GetMapping("/userregister")
    public String showUserRegister(Model model) {
        model.addAttribute("user", new User());
        return "userregistration";
    }

    @PostMapping("/userregister")
    public String registerUser(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password) {
        userService.registerUser(fullName, email, phone, password);
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            Model model,
            HttpSession session) {

        User logged = userService.login(email, password);
        if (logged == null) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
        session.setAttribute("loggedInUser", logged);

        // Admin goes straight to dashboard
        if (logged.isAdmin()) return "redirect:/admin";
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // Admin dashboard
    @GetMapping("/admin")
    public String showAdminDashboard(HttpSession session, Model model) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null || !logged.isAdmin()) return "redirect:/";
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("userCount", users.size());
        return "admin";
    }

    // REST API
    @GetMapping("/api/users")
    @ResponseBody
    public List<User> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "status", "error",
                    "message", "User not found"
            ));
        }
        return ResponseEntity.ok(user);
    }

    @PostMapping("/api/users")
    @ResponseBody
    public User createUser(@RequestBody User user) {
        return userService.registerUser(
                user.getFullName(), user.getEmail(),
                user.getPhone(), user.getPassword());
    }

    @PutMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updated = userService.updateUser(id, user);
        if (updated == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "status", "error",
                    "message", "User not found"
            ));
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        boolean deleted = userService.deleteUser(id);
        if (!deleted) {
            return ResponseEntity.status(404).body(Map.of(
                    "status", "error",
                    "message", "User not found"
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "User deleted successfully"
        ));
    }

    @GetMapping("/api/users/me")
    @ResponseBody
    public Object getCurrentUser(HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) return Map.of("status", "error", "message", "Not logged in");
        return logged;
    }

    @DeleteMapping("/api/users")
    @ResponseBody
    public ResponseEntity<?> deleteAllUsers() {

        int deletedCount = userService.deleteAllUsers();

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "deletedCount", deletedCount,
                "message", "All users deleted"
        ));
    }
}