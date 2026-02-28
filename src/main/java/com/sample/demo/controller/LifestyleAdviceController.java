package com.sample.demo.controller;

import com.sample.demo.entity.LifestyleAdvice;
import com.sample.demo.repository.LifestyleAdviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lifestyleadvice")
public class LifestyleAdviceController {

    @Autowired
    private LifestyleAdviceRepository repo;

    @GetMapping("/search")
    public List<LifestyleAdvice> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<LifestyleAdvice> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public LifestyleAdvice create(@RequestBody LifestyleAdvice e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public LifestyleAdvice update(@PathVariable Long id, @RequestBody LifestyleAdvice incoming) {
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
