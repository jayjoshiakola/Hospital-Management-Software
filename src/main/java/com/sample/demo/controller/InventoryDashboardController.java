package com.sample.demo.controller;

import com.sample.demo.dto.InventoryDashboardView;
import com.sample.demo.service.InventoryAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InventoryDashboardController {

    @Autowired
    private InventoryAnalyticsService inventoryAnalyticsService;

    @GetMapping("/inventory")
    public String inventoryDashboard(Model model) {
        InventoryDashboardView dashboard = inventoryAnalyticsService.buildDashboard();
        model.addAttribute("dashboard", dashboard);
        return "inventory/dashboard";
    }
}
