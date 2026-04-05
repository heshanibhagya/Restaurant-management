package com.sliit.restaurantmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping({"/", "/billing"})
    public String billingPage() {
        return "billing";
    }

    @GetMapping("/sentiment")
    public String sentimentPage() {
        return "sentiment";
    }
}

