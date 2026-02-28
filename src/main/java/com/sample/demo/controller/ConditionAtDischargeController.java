package com.sample.demo.controller;

import com.sample.demo.entity.ConditionAtDischarge;
import com.sample.demo.repository.ConditionAtDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conditionatdischarge")
public class ConditionAtDischargeController {

    @Autowired
    private ConditionAtDischargeRepository repo;

    @GetMapping("/search")
    public List<ConditionAtDischarge> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ConditionAtDischarge> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ConditionAtDischarge create(@RequestBody ConditionAtDischarge e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public ConditionAtDischarge update(@PathVariable Long id, @RequestBody ConditionAtDischarge incoming) {
        ConditionAtDischarge existing = repo.findById(id).orElseThrow(() -> new RuntimeException("ConditionAtDischarge not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ConditionAtDischarge existing = repo.findById(id).orElse(null);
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
