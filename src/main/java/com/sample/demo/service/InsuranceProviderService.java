package com.sample.demo.service;

import com.sample.demo.entity.InsuranceProvider;
import com.sample.demo.repository.InsuranceProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsuranceProviderService {

    @Autowired
    private InsuranceProviderRepository repository;

    public List<InsuranceProvider> findAll() {
        return repository.findAll();
    }

    public InsuranceProvider save(InsuranceProvider entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public InsuranceProvider findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}