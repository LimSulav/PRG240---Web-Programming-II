package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/userregister")
    public String showRegister(Model model) {
        model.addAttribute("user", new User());
        return "userregistration";
    }

    @PostMapping("/userregister")
    public String register(User user) {

    userService.registerUser(
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getPassword()
    );

    
    return "redirect:/register";
}
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(User user, Model model) {
        User logged = userService.login(user.getEmail(), user.getPassword());

        if (logged == null) {
            model.addAttribute("error", "Invalid credentials");
            return "login";
        }

        model.addAttribute("user", logged);
        return "loginsuccess";
    }

    // ===== API =====

    @GetMapping("/api/users")
    @ResponseBody
    public java.util.List<User> getUsers() {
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