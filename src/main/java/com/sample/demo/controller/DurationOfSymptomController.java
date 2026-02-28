package com.sample.demo.controller;

import com.sample.demo.entity.DurationOfSymptom;
import com.sample.demo.repository.DurationOfSymptomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/durationofsymptom")
public class DurationOfSymptomController {

    @Autowired
    private DurationOfSymptomRepository repo;

    @GetMapping("/search")
    public List<DurationOfSymptom> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<DurationOfSymptom> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public DurationOfSymptom create(@RequestBody DurationOfSymptom e) {
        return repo.save(e);
    }
}
