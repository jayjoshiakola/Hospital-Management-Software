package com.sample.demo.controller;

import com.sample.demo.entity.SurgicalHistoryEvent;
import com.sample.demo.repository.SurgicalHistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/surgicalhistoryevent")
public class SurgicalHistoryEventController {

    @Autowired
    private SurgicalHistoryEventRepository repo;

    @GetMapping("/search")
    public List<SurgicalHistoryEvent> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<SurgicalHistoryEvent> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public SurgicalHistoryEvent create(@RequestBody SurgicalHistoryEvent e) {
        return repo.save(e);
    }
}
