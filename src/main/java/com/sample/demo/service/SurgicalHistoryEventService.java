package com.sample.demo.service;

import com.sample.demo.entity.SurgicalHistoryEvent;
import com.sample.demo.repository.SurgicalHistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SurgicalHistoryEventService {

    @Autowired
    private SurgicalHistoryEventRepository repository;

    public List<SurgicalHistoryEvent> findAll() {
        return repository.findAll();
    }

    public SurgicalHistoryEvent save(SurgicalHistoryEvent entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public SurgicalHistoryEvent findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}