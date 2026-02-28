package com.sample.demo.controller;

import com.sample.demo.dto.InventoryTallyForm;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.service.InventoryItemService;
import com.sample.demo.service.InventoryTallyService;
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
@RequestMapping("/inventory/tally")
public class InventoryTallyController {

    @Autowired
    private InventoryItemService itemService;

    @Autowired
    private InventoryTallyService tallyService;

    @ModelAttribute("items")
    public List<InventoryItem> items() {
        return itemService.findActive();
    }

    @GetMapping
    public String tallyPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new InventoryTallyForm());
        }
        model.addAttribute("recentTallies", tallyService.recentTallies(LocalDate.now().minusDays(14), LocalDate.now()));
        return "inventory/tally";
    }

    @PostMapping
    public String recordTally(@ModelAttribute("form") InventoryTallyForm form, RedirectAttributes redirectAttributes) {
        InventoryItem item = form.getItemId() == null ? null : itemService.findById(form.getItemId());
        if (item == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid inventory item");
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/inventory/tally";
        }
        if (form.getCountedQuantity() < 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Counted quantity cannot be negative");
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/inventory/tally";
        }
        tallyService.recordTally(item, form.getCountedQuantity(),
            StringUtils.hasText(form.getNotes()) ? form.getNotes().trim() : null,
            StringUtils.hasText(form.getRecordedBy()) ? form.getRecordedBy().trim() : null,
            LocalDate.now());
        redirectAttributes.addFlashAttribute("successMessage", "Tally recorded and stock updated");
        return "redirect:/inventory/tally";
    }
}
