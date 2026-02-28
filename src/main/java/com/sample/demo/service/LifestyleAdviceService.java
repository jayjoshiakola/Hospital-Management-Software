package com.sample.demo.service;

import com.sample.demo.entity.LifestyleAdvice;
import com.sample.demo.repository.LifestyleAdviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LifestyleAdviceService {

    @Autowired
    private LifestyleAdviceRepository repository;

    public List<LifestyleAdvice> findAll() {
        return repository.findAll();
    }

    public LifestyleAdvice save(LifestyleAdvice entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public LifestyleAdvice findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}