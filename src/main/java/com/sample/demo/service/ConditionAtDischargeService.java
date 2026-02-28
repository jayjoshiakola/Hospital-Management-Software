package com.sample.demo.service;

import com.sample.demo.entity.ConditionAtDischarge;
import com.sample.demo.repository.ConditionAtDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConditionAtDischargeService {

    @Autowired
    private ConditionAtDischargeRepository repository;

    public List<ConditionAtDischarge> findAll() {
        return repository.findAll();
    }

    public ConditionAtDischarge save(ConditionAtDischarge entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ConditionAtDischarge findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}