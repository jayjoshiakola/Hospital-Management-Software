package com.sample.demo.controller;

import com.sample.demo.entity.ProvisionalDiagnosis;
import com.sample.demo.repository.ProvisionalDiagnosisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/provisionaldiagnosis")
public class ProvisionalDiagnosisController {

    @Autowired
    private ProvisionalDiagnosisRepository repo;

    @GetMapping("/search")
    public List<ProvisionalDiagnosis> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ProvisionalDiagnosis> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ProvisionalDiagnosis create(@RequestBody ProvisionalDiagnosis e) {
        return repo.save(e);
    }
}
