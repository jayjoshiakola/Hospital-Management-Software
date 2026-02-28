package com.sample.demo.controller;

import com.sample.demo.entity.InvestigationDone;
import com.sample.demo.repository.InvestigationDoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investigationdone")
public class InvestigationDoneController {

    @Autowired
    private InvestigationDoneRepository repo;

    @GetMapping("/search")
    public List<InvestigationDone> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<InvestigationDone> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public InvestigationDone create(@RequestBody InvestigationDone e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public InvestigationDone update(@PathVariable Long id, @RequestBody InvestigationDone incoming) {
        InvestigationDone existing = repo.findById(id).orElseThrow(() -> new RuntimeException("InvestigationDone not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        InvestigationDone existing = repo.findById(id).orElse(null);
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
