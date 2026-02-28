package com.sample.demo.controller;

import com.sample.demo.entity.ReasonForAdmission;
import com.sample.demo.repository.ReasonForAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reasonforadmission")
public class ReasonForAdmissionController {

    @Autowired
    private ReasonForAdmissionRepository repo;

    @GetMapping("/search")
    public List<ReasonForAdmission> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ReasonForAdmission> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ReasonForAdmission create(@RequestBody ReasonForAdmission e) {
        return repo.save(e);
    }
}
