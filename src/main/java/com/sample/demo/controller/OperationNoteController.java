package com.sample.demo.controller;

import com.sample.demo.entity.OperationNote;
import com.sample.demo.repository.OperationNoteRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operationnote")
public class OperationNoteController {

    @Autowired
    private OperationNoteRepository repository;

    @GetMapping("/search")
    public List<OperationNote> search(@RequestParam("query") String query) {
        return repository.findByTextContainingIgnoreCaseAndIsDeletedFalse(query);
    }

    @GetMapping("/byIds")
    public List<OperationNote> byIds(@RequestParam("ids") List<Long> ids) {
        return repository.findAllById(ids);
    }

    @PostMapping
    public OperationNote create(@RequestBody OperationNote entity) {
        return repository.save(entity);
    }

    @PutMapping("/{id}")
    public OperationNote update(@PathVariable Long id, @RequestBody OperationNote incoming) {
        OperationNote existing = repository.findById(id).orElseThrow(() -> new RuntimeException("OperationNote not found"));
        if (incoming.getText() != null) {
            try { existing.getClass().getMethod("setText", String.class).invoke(existing, incoming.getText()); } catch (Exception ex) { existing.setText(incoming.getText()); }
        }
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        OperationNote existing = repository.findById(id).orElse(null);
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
