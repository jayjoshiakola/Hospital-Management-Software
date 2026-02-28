package com.sample.demo.controller;

import com.sample.demo.dto.InventoryAdjustmentForm;
import com.sample.demo.entity.InventoryAdjustment;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.service.InventoryAdjustmentService;
import com.sample.demo.service.InventoryItemService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory/adjustments")
public class InventoryAdjustmentController {

    @Autowired
    private InventoryItemService itemService;

    @Autowired
    private InventoryAdjustmentService adjustmentService;

    @ModelAttribute("items")
    public List<InventoryItem> items() {
        return itemService.findActive();
    }

    @GetMapping("/new")
    public String newAdjustment(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new InventoryAdjustmentForm());
        }
        model.addAttribute("recentAdjustments", adjustmentService.recentAdjustments(LocalDate.now().minusDays(14), LocalDate.now()));
        return "inventory/adjustment-form";
    }

    @PostMapping
    public String record(@ModelAttribute("form") InventoryAdjustmentForm form, RedirectAttributes redirectAttributes) {
        InventoryItem item = form.getItemId() == null ? null : itemService.findById(form.getItemId());
        if (item == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid inventory item");
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/inventory/adjustments/new";
        }
        if (form.getQuantity() <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Quantity must be greater than zero");
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/inventory/adjustments/new";
        }
        InventoryAdjustment.AdjustmentType type = form.getType() == null ? InventoryAdjustment.AdjustmentType.LOSS : form.getType();
        int quantityChange = -Math.abs(form.getQuantity());
        adjustmentService.recordAdjustment(item, quantityChange, type, StringUtils.hasText(form.getReason()) ? form.getReason().trim() : null,
            StringUtils.hasText(form.getRecordedBy()) ? form.getRecordedBy().trim() : null, LocalDate.now());
        redirectAttributes.addFlashAttribute("successMessage", "Adjustment recorded and stock updated");
        return "redirect:/inventory/adjustments/new";
    }
}
