package com.sample.demo.ui.controller;


import com.sample.demo.entity.Patient;
import com.sample.demo.entity.PatientAppointment;
import com.sample.demo.service.PatientService;
import com.sample.demo.service.PatientAppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/appointments")
public class AppointmentUiController {

    @Autowired
    private PatientService patientService;
    @Autowired
    private PatientAppointmentService appointmentService;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        List<Patient> patients = patientService.findAll();
        model.addAttribute("appointment", new PatientAppointment());
        model.addAttribute("patients", patients);
        return "create-appointment";
    }

    @PostMapping("/create")
    public String createAppointment(@ModelAttribute("appointment") PatientAppointment appointment,
                                    @RequestParam("appointmentDate") String appointmentDate,
                                    @RequestParam("appointmentTime") String appointmentTime) {
        appointment.setCreatedAt(java.time.LocalDateTime.of(
                java.time.LocalDate.parse(appointmentDate),
                java.time.LocalTime.parse(appointmentTime)
        ));
        appointmentService.save(appointment);
        return "redirect:/appointments/list";
    }
}
