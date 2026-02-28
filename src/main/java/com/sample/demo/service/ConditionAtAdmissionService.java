package com.sample.demo.service;

import com.sample.demo.entity.ConditionAtAdmission;
import com.sample.demo.repository.ConditionAtAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConditionAtAdmissionService {

    @Autowired
    private ConditionAtAdmissionRepository repository;

    public List<ConditionAtAdmission> findAll() {
        return repository.findAll();
    }

    public ConditionAtAdmission save(ConditionAtAdmission entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ConditionAtAdmission findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}