package com.sample.demo.controller;

import com.sample.demo.entity.ChiefComplaint;
import com.sample.demo.repository.ChiefComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chiefcomplaint")
public class ChiefComplaintController {

    @Autowired
    private ChiefComplaintRepository repo;

    @GetMapping("/search")
    public List<ChiefComplaint> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ChiefComplaint> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ChiefComplaint create(@RequestBody ChiefComplaint e) {
        return repo.save(e);
    }
}
