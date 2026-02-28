package com.sample.demo.controller;

import com.sample.demo.entity.ConditionAtAdmission;
import com.sample.demo.repository.ConditionAtAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conditionatadmission")
public class ConditionAtAdmissionController {

    @Autowired
    private ConditionAtAdmissionRepository repo;

    @GetMapping("/search")
    public List<ConditionAtAdmission> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ConditionAtAdmission> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ConditionAtAdmission create(@RequestBody ConditionAtAdmission e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public ConditionAtAdmission update(@PathVariable Long id, @RequestBody ConditionAtAdmission incoming) {
        ConditionAtAdmission existing = repo.findById(id).orElseThrow(() -> new RuntimeException("ConditionAtAdmission not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ConditionAtAdmission existing = repo.findById(id).orElse(null);
        if (existing == null) return;
        try {
            java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
            f.setAccessible(true);
            f.set(existing, true);
        } catch (Exception ignore) {
            try { existing.getClass().getMethod("setIsDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception ex) { /* ignore */ } }
        }
        repo.save(existing);
    }
}
