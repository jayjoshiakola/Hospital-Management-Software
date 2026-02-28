package com.sample.demo.controller;

import com.sample.demo.entity.DateOfDischarge;
import com.sample.demo.repository.DateOfDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dateofdischarge")
public class DateOfDischargeController {

    @Autowired
    private DateOfDischargeRepository repo;

    @GetMapping("/search")
    public List<DateOfDischarge> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<DateOfDischarge> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public DateOfDischarge create(@RequestBody DateOfDischarge e) {
        return repo.save(e);
    }
}
