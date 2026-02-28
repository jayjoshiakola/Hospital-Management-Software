package com.sample.demo.controller;

import com.sample.demo.entity.PhysicalExaminationFinding;
import com.sample.demo.repository.PhysicalExaminationFindingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/physicalexaminationfinding")
public class PhysicalExaminationFindingController {

    @Autowired
    private PhysicalExaminationFindingRepository repo;

    @GetMapping("/search")
    public List<PhysicalExaminationFinding> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<PhysicalExaminationFinding> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public PhysicalExaminationFinding create(@RequestBody PhysicalExaminationFinding e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public PhysicalExaminationFinding update(@PathVariable Long id, @RequestBody PhysicalExaminationFinding incoming) {
        return repo.findById(id).map(existing -> {
            existing.setText(incoming.getText());
            existing.setDetails(incoming.getDetails());
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.findById(id).map(existing -> {
            try {
                java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
                f.setAccessible(true);
                f.setBoolean(existing, true);
            } catch (Exception ex) {
                try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { /* ignore */ }
            }
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }
}
