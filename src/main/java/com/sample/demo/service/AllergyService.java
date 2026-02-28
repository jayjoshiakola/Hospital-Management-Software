package com.sample.demo.service;

import com.sample.demo.entity.Allergy;
import com.sample.demo.repository.AllergyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AllergyService {

    @Autowired
    private AllergyRepository repository;

    public List<Allergy> findAll() {
        return repository.findAll();
    }

    public Allergy save(Allergy entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Allergy findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}