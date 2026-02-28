package com.sample.demo.service;

import com.sample.demo.entity.EmpanelledServiceProvider;
import com.sample.demo.repository.EmpanelledServiceProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmpanelledServiceProviderService {

    @Autowired
    private EmpanelledServiceProviderRepository repository;

    public List<EmpanelledServiceProvider> findAll() {
        return repository.findAll();
    }

    public EmpanelledServiceProvider save(EmpanelledServiceProvider entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public EmpanelledServiceProvider findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}