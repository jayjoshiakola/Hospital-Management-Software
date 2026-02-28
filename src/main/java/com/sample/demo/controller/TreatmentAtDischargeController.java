package com.sample.demo.controller;

import com.sample.demo.entity.TreatmentAtDischarge;
import com.sample.demo.repository.TreatmentAtDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/treatmentatdischarge")
public class TreatmentAtDischargeController {

    @Autowired
    private TreatmentAtDischargeRepository repo;

    @GetMapping("/search")
    public List<TreatmentAtDischarge> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<TreatmentAtDischarge> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public TreatmentAtDischarge create(@RequestBody TreatmentAtDischarge e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public TreatmentAtDischarge update(@PathVariable Long id, @RequestBody TreatmentAtDischarge incoming) {
        TreatmentAtDischarge existing = repo.findById(id).orElseThrow(() -> new RuntimeException("TreatmentAtDischarge not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        TreatmentAtDischarge existing = repo.findById(id).orElse(null);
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
