package com.example.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // /register is the public alias that forwards to /employee/register
    @GetMapping("/register")
    public String employeeRegisterAlias() {
        return "forward:/employee/register";
    }
}
