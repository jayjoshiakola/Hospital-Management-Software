package com.sample.demo.service;

import com.sample.demo.entity.CurrentMedication;
import com.sample.demo.repository.CurrentMedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CurrentMedicationService {

    @Autowired
    private CurrentMedicationRepository repository;

    public List<CurrentMedication> findAll() {
        return repository.findAll();
    }

    public CurrentMedication save(CurrentMedication entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public CurrentMedication findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}