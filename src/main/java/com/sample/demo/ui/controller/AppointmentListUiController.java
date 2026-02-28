package com.sample.demo.ui.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppointmentListUiController {

    @GetMapping("/appointments/list")
    public String appointmentListPage() {
        // All data is fetched via AJAX REST calls!
        return "appointment-list";
    }
}