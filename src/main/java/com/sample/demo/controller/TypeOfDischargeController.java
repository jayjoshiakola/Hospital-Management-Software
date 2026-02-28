package com.sample.demo.controller;

import com.sample.demo.entity.TypeOfDischarge;
import com.sample.demo.repository.TypeOfDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/typeofdischarge")
public class TypeOfDischargeController {

    @Autowired
    private TypeOfDischargeRepository repo;

    @GetMapping("/search")
    public List<TypeOfDischarge> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<TypeOfDischarge> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public TypeOfDischarge create(@RequestBody TypeOfDischarge e) {
        return repo.save(e);
    }
}
