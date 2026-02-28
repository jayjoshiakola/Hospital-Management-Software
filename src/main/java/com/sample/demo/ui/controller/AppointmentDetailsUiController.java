package com.sample.demo.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AppointmentDetailsUiController {

    @GetMapping("/appointment-details")
    public String appointmentDetailsPage(@RequestParam("id") Long id) {
        // No need to add model attributes; AJAX will fetch appointment/patient/details
        return "appointment-details";
    }
}
