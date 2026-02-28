package com.sample.demo.ui.controller;

import com.sample.demo.entity.Patient;
import com.sample.demo.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

@Controller
@RequestMapping("/patients")
public class PatientUIController {

    @Autowired
    private PatientService patientService;
    @Autowired
    private com.sample.demo.service.PatientAppointmentService appointmentService;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "create-patient";
    }

    @PostMapping("/create")
    public String createPatient(
            @ModelAttribute("patient") Patient patient,
            @RequestParam(value = "fileInput", required = false) MultipartFile[] files,
            @RequestParam(value = "appointmentDate", required = false) String appointmentDate,
            @RequestParam(value = "appointmentTime", required = false) String appointmentTime,
            Model model ) {
        patientService.save(patient);

        // Create appointment for this patient. If date/time provided, use it; otherwise use now
        try {
            java.time.LocalDateTime when = null;
            if (appointmentDate != null && !appointmentDate.isBlank()) {
                java.time.LocalDate d = java.time.LocalDate.parse(appointmentDate);
                if (appointmentTime != null && !appointmentTime.isBlank()) {
                    java.time.LocalTime t = java.time.LocalTime.parse(appointmentTime);
                    when = java.time.LocalDateTime.of(d, t);
                } else {
                    when = d.atStartOfDay();
                }
            }

            com.sample.demo.entity.PatientAppointment appt = new com.sample.demo.entity.PatientAppointment();
            appt.setPatient(patient);
            appt.setCreatedAt(when != null ? when : java.time.LocalDateTime.now());
            appointmentService.save(appt);
        } catch (Exception ex) {
            // don't block patient creation on appointment creation failure; log and continue
            ex.printStackTrace();
        }

        // Save files to "uploads/patient_{id}/" (create directory if needed)
        if (files != null && files.length > 0) {
            Long patientId = patient.getId();
            Path uploadDir = Paths.get("uploads/patient_" + patientId);
            try {
                Files.createDirectories(uploadDir);
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        Path filePath = uploadDir.resolve(file.getOriginalFilename());
                        file.transferTo(filePath.toFile());
                    }
                }
            } catch (IOException e) {
                // You may want to handle or log the error
                e.printStackTrace();
            }
        }

        model.addAttribute("patientId", patient.getId());
        // Redirect to appointments list after creating patient and appointment
        // If you prefer to redirect to the created appointment's detail page, change to:
        // return "redirect:/appointment-details?id=" + savedAppt.getId();
        return "redirect:/appointments/list";
    }

    @GetMapping("/list")
    public String listPatients(Model model) {
        model.addAttribute("patients", patientService.findAll());
        return "list-patients";
    }
}
