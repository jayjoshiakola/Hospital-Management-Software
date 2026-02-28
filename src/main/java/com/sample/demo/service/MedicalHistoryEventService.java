package com.sample.demo.service;

import com.sample.demo.entity.MedicalHistoryEvent;
import com.sample.demo.repository.MedicalHistoryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicalHistoryEventService {

    @Autowired
    private MedicalHistoryEventRepository repository;

    public List<MedicalHistoryEvent> findAll() {
        return repository.findAll();
    }

    public MedicalHistoryEvent save(MedicalHistoryEvent entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public MedicalHistoryEvent findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}