// package com.example.controller;

// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.*;
// import com.example.model.User;

// @Controller
// public class UserController {

//     // Open registration form
//     @GetMapping("/register")
//     public String showRegistrationForm(Model model) {
//         model.addAttribute("user", new User());
//         return "userregistration"; // points to userregistration.jsp
//     }

//     // Handle registration form submit
//     @PostMapping("/register")
//     public String submitRegistration(@ModelAttribute("user") User user, Model model) {
//         // Send user data to the summary page
//         model.addAttribute("user", user);
//         return "usersummary"; // points to usersummary.jsp
//     }
// }