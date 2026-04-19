package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===================== INDEX =====================

    @GetMapping({"/", "/index"})
    public String showIndex() {
        return "index";
    }

    // ===================== USER REGISTRATION =====================

    @GetMapping("/userregister")
    public String showUserRegister(Model model) {
        model.addAttribute("user", new User());
        return "userregistration";
    }

    // POST /userregister — saves the user, then redirects to employee registration
    @PostMapping("/userregister")
    public String registerUser(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            Model model) {

        User saved = userService.registerUser(fullName, email, phone, password);
        model.addAttribute("user", saved);
        // After user registration -> go to employee registration
        return "redirect:/register";
    }

    // ===================== LOGIN =====================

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

        // Store in session so SessionAuthInterceptor allows /employee/** access
        session.setAttribute("loggedInUser", logged);
        model.addAttribute("user", logged);
        return "loginsuccess";
    }

    // ===================== LOGOUT =====================

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ===================== REST API (Postman) =====================

    @GetMapping("/api/users")
    @ResponseBody
    public List<User> getUsers() {
        return userService.getAllUsers();
    }

    @PostMapping("/api/users")
    @ResponseBody
    public User createUser(@RequestBody User user) {
        return userService.registerUser(
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getPassword()
        );
    }
}
