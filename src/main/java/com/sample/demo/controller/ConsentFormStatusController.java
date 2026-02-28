package com.sample.demo.controller;

import com.sample.demo.entity.ConsentFormStatus;
import com.sample.demo.repository.ConsentFormStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consentformstatus")
public class ConsentFormStatusController {

    @Autowired
    private ConsentFormStatusRepository repo;

    @GetMapping("/search")
    public List<ConsentFormStatus> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ConsentFormStatus> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ConsentFormStatus create(@RequestBody ConsentFormStatus e) {
        return repo.save(e);
    }
}
