package com.example.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.model.User;

@Controller
public class UserController {

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "userregistration";
    }

    @PostMapping("/register")
    public String submitRegistration(@ModelAttribute("user") User user, Model model) {
        model.addAttribute("user", user);
        return "usersummary";
    }
    // Show login page
    @GetMapping("/login")
    public String showLoginForm(Model model) {
     model.addAttribute("user", new User());
        return "login";
    }

    // Handle login
    @PostMapping("/login")
    public String processLogin(@ModelAttribute("user") User user, Model model) {
        model.addAttribute("user", user);
        return "loginsuccess";
    }
    @GetMapping("/index")
    public String showHomePage() {
        return "index"; 
    }
}

