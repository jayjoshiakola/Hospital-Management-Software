package com.sample.demo.controller;

import com.sample.demo.entity.PatientAppointment;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.service.PatientAppointmentService;
import com.sample.demo.service.InventoryItemService;
import com.sample.demo.service.PatientService;
import com.sample.demo.service.IndoorAdmissionService;
import com.sample.demo.service.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class DashboardController {
    @Autowired
    private PatientAppointmentService appointmentService;
    @Autowired
    private InventoryItemService inventoryItemService;
    @Autowired
    private PatientService patientService;
    @Autowired
    private IndoorAdmissionService indoorAdmissionService;
    @Autowired
    private BillService billService;

    @GetMapping("/")
    public String dashboard(Model model) {
    // Today's Revenue
    model.addAttribute("todayRevenue", billService.getTodayRevenue());
    // Today OPD count
    List<PatientAppointment> todayAppointments = appointmentService.findAppointmentsOn(LocalDate.now());
    model.addAttribute("todayOpdCount", todayAppointments.size());

    // Appointments Table
    model.addAttribute("appointments", todayAppointments.stream().map(appt -> new AppointmentRow(
        appt.getPatient() != null ? appt.getPatient().getName() : "Unknown",
        appt.getCreatedAt() != null ? appt.getCreatedAt().toLocalTime().toString() : "",
        "Confirmed" // Replace with real status if available
    )).collect(Collectors.toList()));

    // Inventory Tab (all items)
    List<InventoryItem> allItems = inventoryItemService.findAll();
    List<InventoryRow> inventoryRows = allItems.stream()
        .map(item -> new InventoryRow(item.getName(), item.getStock() + " units"))
        .collect(Collectors.toList());
    model.addAttribute("lowStockItems", inventoryRows);

    // Patient Trends (last 7 days)
    List<Integer> patientTrends = new java.util.ArrayList<>();
    for (int i = 6; i >= 0; i--) {
        LocalDate day = LocalDate.now().minusDays(i);
        int count = appointmentService.findAppointmentsOn(day).size();
        patientTrends.add(count);
    }
    model.addAttribute("patientTrends", patientTrends);

    // IPD Patient Count (currently admitted)
    long ipdCount = indoorAdmissionService.countCurrentlyAdmitted();
    model.addAttribute("ipdCount", ipdCount);

    return "index";
    }

    public static class AppointmentRow {
        public String patientName;
        public String time;
        public String status;
        public AppointmentRow(String patientName, String time, String status) {
            this.patientName = patientName;
            this.time = time;
            this.status = status;
        }
        public String getPatientName() { return patientName; }
        public String getTime() { return time; }
        public String getStatus() { return status; }
    }

    public static class InventoryRow {
        public String name;
        public String stock;
        public InventoryRow(String name, String stock) {
            this.name = name;
            this.stock = stock;
        }
        public String getName() { return name; }
        public String getStock() { return stock; }
    }
}
