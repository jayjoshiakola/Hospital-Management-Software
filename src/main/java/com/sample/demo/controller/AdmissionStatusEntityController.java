package com.sample.demo.controller;

import com.sample.demo.entity.AdmissionStatusEntity;
import com.sample.demo.repository.AdmissionStatusEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admissionstatusentity")
public class AdmissionStatusEntityController {

    @Autowired
    private AdmissionStatusEntityRepository repo;

    @GetMapping("/search")
    public List<AdmissionStatusEntity> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<AdmissionStatusEntity> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public AdmissionStatusEntity create(@RequestBody AdmissionStatusEntity e) {
        return repo.save(e);
    }
}
