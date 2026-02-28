package com.sample.demo.controller;

import com.sample.demo.entity.TreatmentGiven;
import com.sample.demo.repository.TreatmentGivenRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/treatmentgiven")
public class TreatmentGivenController {

    @Autowired
    private TreatmentGivenRepository repository;

    @GetMapping("/search")
    public List<TreatmentGiven> search(@RequestParam("query") String query) {
        return repository.findByTextContainingIgnoreCaseAndIsDeletedFalse(query);
    }

    @GetMapping("/byIds")
    public List<TreatmentGiven> byIds(@RequestParam("ids") List<Long> ids) {
        return repository.findAllById(ids);
    }

    @PostMapping
    public TreatmentGiven create(@RequestBody TreatmentGiven entity) {
        return repository.save(entity);
    }

    @PutMapping("/{id}")
    public TreatmentGiven update(@PathVariable Long id, @RequestBody TreatmentGiven incoming) {
        TreatmentGiven existing = repository.findById(id).orElseThrow(() -> new RuntimeException("TreatmentGiven not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        TreatmentGiven existing = repository.findById(id).orElse(null);
        if (existing == null) return;
        try {
            java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
            f.setAccessible(true);
            f.set(existing, true);
        } catch (Exception ignore) {
            try { existing.getClass().getMethod("setIsDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception ex) { /* ignore */ } }
        }
        repository.save(existing);
    }
}
