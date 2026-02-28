package com.sample.demo.controller;

import com.sample.demo.entity.AdmissionNote;
import com.sample.demo.repository.AdmissionNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admissionnote")
public class AdmissionNoteController {

    @Autowired
    private AdmissionNoteRepository repo;

    @GetMapping("/search")
    public List<AdmissionNote> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<AdmissionNote> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public AdmissionNote create(@RequestBody AdmissionNote e) {
        return repo.save(e);
    }
}
