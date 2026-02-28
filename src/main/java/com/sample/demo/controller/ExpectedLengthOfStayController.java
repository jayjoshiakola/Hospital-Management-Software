package com.sample.demo.controller;

import com.sample.demo.entity.ExpectedLengthOfStay;
import com.sample.demo.repository.ExpectedLengthOfStayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expectedlengthofstay")
public class ExpectedLengthOfStayController {

    @Autowired
    private ExpectedLengthOfStayRepository repo;

    @GetMapping("/search")
    public List<ExpectedLengthOfStay> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<ExpectedLengthOfStay> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public ExpectedLengthOfStay create(@RequestBody ExpectedLengthOfStay e) {
        return repo.save(e);
    }
}
