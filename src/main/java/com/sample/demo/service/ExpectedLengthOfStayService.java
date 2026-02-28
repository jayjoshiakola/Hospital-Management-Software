package com.sample.demo.service;

import com.sample.demo.entity.ExpectedLengthOfStay;
import com.sample.demo.repository.ExpectedLengthOfStayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpectedLengthOfStayService {

    @Autowired
    private ExpectedLengthOfStayRepository repository;

    public List<ExpectedLengthOfStay> findAll() {
        return repository.findAll();
    }

    public ExpectedLengthOfStay save(ExpectedLengthOfStay entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ExpectedLengthOfStay findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}