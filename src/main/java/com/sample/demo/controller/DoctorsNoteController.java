package com.sample.demo.controller;

import com.sample.demo.entity.DoctorsNote;
import com.sample.demo.repository.DoctorsNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctorsnote")
public class DoctorsNoteController {

    @Autowired
    private DoctorsNoteRepository repo;

    @GetMapping("/search")
    public List<DoctorsNote> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<DoctorsNote> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public DoctorsNote create(@RequestBody DoctorsNote e) {
        return repo.save(e);
    }
}
