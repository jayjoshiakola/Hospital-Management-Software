package com.sample.demo.controller;

import com.sample.demo.entity.InsuranceProvider;
import com.sample.demo.repository.InsuranceProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insuranceprovider")
public class InsuranceProviderController {

    @Autowired
    private InsuranceProviderRepository repo;

    @GetMapping("/search")
    public List<InsuranceProvider> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<InsuranceProvider> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public InsuranceProvider create(@RequestBody InsuranceProvider e) {
        return repo.save(e);
    }
}
