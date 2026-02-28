package com.sample.demo.controller;

import com.sample.demo.entity.InitialVital;
import com.sample.demo.repository.InitialVitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/initialvital")
public class InitialVitalController {

    @Autowired
    private InitialVitalRepository repo;

    @GetMapping("/search")
    public List<InitialVital> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<InitialVital> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public InitialVital create(@RequestBody InitialVital e) {
        return repo.save(e);
    }
}
