package com.sample.demo.controller;

import com.sample.demo.entity.DiagnosisOnAdmission;
import com.sample.demo.repository.DiagnosisOnAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diagnosisonadmission")
public class DiagnosisOnAdmissionController {

    @Autowired
    private DiagnosisOnAdmissionRepository repo;

    @GetMapping("/search")
    public List<DiagnosisOnAdmission> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<DiagnosisOnAdmission> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public DiagnosisOnAdmission create(@RequestBody DiagnosisOnAdmission e) {
        return repo.save(e);
    }
}
