package com.sample.demo.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BillingUiController {

    @GetMapping("/billing")
    public String billingPage() {
        return "billing";
    }
}
