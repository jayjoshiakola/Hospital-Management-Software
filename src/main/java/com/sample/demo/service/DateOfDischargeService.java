package com.sample.demo.service;

import com.sample.demo.entity.DateOfDischarge;
import com.sample.demo.repository.DateOfDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DateOfDischargeService {

    @Autowired
    private DateOfDischargeRepository repository;

    public List<DateOfDischarge> findAll() {
        return repository.findAll();
    }

    public DateOfDischarge save(DateOfDischarge entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public DateOfDischarge findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}