package com.epam.edp.demo.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/customer")
public class CustomerController {
    @GetMapping("/")
    public String home() {
        return "Hello Customer how are you";
    }
}
