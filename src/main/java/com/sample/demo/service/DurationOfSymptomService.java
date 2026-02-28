package com.sample.demo.service;

import com.sample.demo.entity.DurationOfSymptom;
import com.sample.demo.repository.DurationOfSymptomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DurationOfSymptomService {

    @Autowired
    private DurationOfSymptomRepository repository;

    public List<DurationOfSymptom> findAll() {
        return repository.findAll();
    }

    public DurationOfSymptom save(DurationOfSymptom entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public DurationOfSymptom findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}