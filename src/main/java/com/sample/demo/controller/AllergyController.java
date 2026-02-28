package com.sample.demo.controller;

import com.sample.demo.entity.Allergy;
import com.sample.demo.repository.AllergyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allergy")
public class AllergyController {

    @Autowired
    private AllergyRepository repo;

    @GetMapping("/search")
    public List<Allergy> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<Allergy> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public Allergy create(@RequestBody Allergy e) {
        return repo.save(e);
    }
}
