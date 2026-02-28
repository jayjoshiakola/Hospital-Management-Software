package com.sample.demo.ui.controller;

import com.sample.demo.entity.Patient;
import com.sample.demo.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PatientDetailsUiController {

    @Autowired
    private PatientService patientService;

    @GetMapping("/patient-details")
    public String patientDetailsPage(@RequestParam("id") Long id, Model model) {
        Patient patient = patientService.findById(id);
        if (patient == null) {
            // Optionally redirect to not-found page or throw exception
            return "redirect:/patients/list";
        }
        model.addAttribute("patient", patient);
        return "patient-details";
    }
}
