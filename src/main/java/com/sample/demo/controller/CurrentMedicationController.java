package com.sample.demo.controller;

import com.sample.demo.entity.CurrentMedication;
import com.sample.demo.repository.CurrentMedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currentmedication")
public class CurrentMedicationController {

    @Autowired
    private CurrentMedicationRepository repo;

    @GetMapping("/search")
    public List<CurrentMedication> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<CurrentMedication> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public CurrentMedication create(@RequestBody CurrentMedication e) {
        return repo.save(e);
    }
}
