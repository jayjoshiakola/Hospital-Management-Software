package com.sample.demo.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndoorAdmissionUiController {

    @GetMapping("/indoor-admissions/list")
    public String list() {
        return "indoor-admissions/list";
    }

    @GetMapping("/indoor-admissions/create")
    public String create() {
        return "indoor-admissions/create";
    }

    @GetMapping("/indoor-admissions/{id}")
    public String details() {
        return "indoor-admissions/detail";
    }
}
