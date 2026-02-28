package com.sample.demo.service;

import com.sample.demo.entity.FamilyHistoryEvent;
import com.sample.demo.repository.FamilyHistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FamilyHistoryEventService {

    @Autowired
    private FamilyHistoryEventRepository repository;

    public List<FamilyHistoryEvent> findAll() {
        return repository.findAll();
    }

    public FamilyHistoryEvent save(FamilyHistoryEvent entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public FamilyHistoryEvent findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}