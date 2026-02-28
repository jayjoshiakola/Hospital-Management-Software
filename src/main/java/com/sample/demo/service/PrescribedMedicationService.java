package com.sample.demo.service;

import com.sample.demo.entity.PrescribedMedication;
import com.sample.demo.repository.PrescribedMedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescribedMedicationService {

    @Autowired
    private PrescribedMedicationRepository repository;

    public List<PrescribedMedication> findAll() {
        return repository.findAll();
    }

    public PrescribedMedication save(PrescribedMedication entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public PrescribedMedication findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}