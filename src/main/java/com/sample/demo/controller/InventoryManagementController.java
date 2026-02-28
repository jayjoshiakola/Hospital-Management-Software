package com.sample.demo.controller;

import com.sample.demo.dto.InventoryItemForm;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.service.InventoryItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory/manage")
public class InventoryManagementController {

    @Autowired
    private InventoryItemService itemService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", itemService.findActive());
        return "inventory/manage";
    }

    @GetMapping("/new")
    public String newItem(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new InventoryItemForm());
        }
        return "inventory/item-form";
    }

    @GetMapping("/{id}/edit")
    public String editItem(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        InventoryItem item = itemService.findById(id);
        if (item == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Inventory item not found");
            return "redirect:/inventory/manage";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(item));
        }
        return "inventory/item-form";
    }

    @PostMapping
    public String save(@ModelAttribute("form") InventoryItemForm form, RedirectAttributes redirectAttributes) {
        String validationError = validate(form);
        if (validationError != null) {
            redirectAttributes.addFlashAttribute("errorMessage", validationError);
            redirectAttributes.addFlashAttribute("form", form);
            return form.getId() == null ? "redirect:/inventory/manage/new" : "redirect:/inventory/manage/" + form.getId() + "/edit";
        }

        InventoryItem item = form.getId() == null ? new InventoryItem() : itemService.findById(form.getId());
        if (item == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Inventory item not found");
            return "redirect:/inventory/manage";
        }
        applyForm(item, form);
        itemService.createOrUpdate(item);
        redirectAttributes.addFlashAttribute("successMessage", "Inventory item saved");
        return "redirect:/inventory/manage";
    }

    private InventoryItemForm toForm(InventoryItem item) {
        InventoryItemForm form = new InventoryItemForm();
        form.setId(item.getId());
        form.setName(item.getName());
        form.setCategory(item.getCategory());
        form.setUnit(item.getUnit());
        form.setLocation(item.getLocation());
        form.setDescription(item.getDescription());
        form.setStock(item.getStock());
        form.setReorderLevel(item.getReorderLevel());
        return form;
    }

    private void applyForm(InventoryItem item, InventoryItemForm form) {
        item.setName(form.getName().trim());
        item.setCategory(StringUtils.hasText(form.getCategory()) ? form.getCategory().trim() : null);
        item.setUnit(form.getUnit().trim());
        item.setLocation(StringUtils.hasText(form.getLocation()) ? form.getLocation().trim() : null);
        item.setDescription(StringUtils.hasText(form.getDescription()) ? form.getDescription().trim() : null);
        item.setStock(Math.max(0, form.getStock()));
        item.setReorderLevel(Math.max(0, form.getReorderLevel()));
    }

    private String validate(InventoryItemForm form) {
        if (!StringUtils.hasText(form.getName())) {
            return "Name is required";
        }
        if (!StringUtils.hasText(form.getUnit())) {
            return "Unit is required";
        }
        if (form.getStock() < 0 || form.getReorderLevel() < 0) {
            return "Quantities cannot be negative";
        }
        if (form.getId() != null && itemService.findById(form.getId()) == null) {
            return "Inventory item not found";
        }
        return null;
    }
}
