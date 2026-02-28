package com.sample.demo.controller;

import com.sample.demo.entity.PreviousMedicalHistory;
import com.sample.demo.repository.PreviousMedicalHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/previousmedicalhistory")
public class PreviousMedicalHistoryController {

    @Autowired
    private PreviousMedicalHistoryRepository repo;

    @GetMapping("/search")
    public List<PreviousMedicalHistory> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<PreviousMedicalHistory> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public PreviousMedicalHistory create(@RequestBody PreviousMedicalHistory e) {
        return repo.save(e);
    }
}
