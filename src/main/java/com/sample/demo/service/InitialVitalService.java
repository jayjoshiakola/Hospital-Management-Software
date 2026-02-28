package com.sample.demo.service;

import com.sample.demo.entity.InitialVital;
import com.sample.demo.repository.InitialVitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InitialVitalService {

    @Autowired
    private InitialVitalRepository repository;

    public List<InitialVital> findAll() {
        return repository.findAll();
    }

    public InitialVital save(InitialVital entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public InitialVital findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}