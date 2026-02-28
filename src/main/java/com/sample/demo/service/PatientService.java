package com.sample.demo.service;

import com.sample.demo.entity.Patient;
import com.sample.demo.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    @Autowired
    private PatientRepository repository;

    private static final int MAX_CREATE_ATTEMPTS = 5;

    @org.springframework.transaction.annotation.Transactional
    public Patient createPatient(Patient p) {
        // normalize name and age like controller previously did
        if (p.getName() != null) p.setName(p.getName()); // uses Patient.setName capitalizer
        if (p.getDateOfBirth() != null && (p.getAge() == null || p.getAge() == 0)) {
            try {
                java.time.Period per = java.time.Period.between(p.getDateOfBirth(), java.time.LocalDate.now());
                p.setAge(per.getYears());
            } catch (Exception ignored) {}
        }

        // Ensure identifier present - @PrePersist will also set it, but set here defensively
        if (p.getIdentifier() == null || p.getIdentifier().isBlank()) {
            p.setIdentifier(java.util.UUID.randomUUID().toString());
        }

        int attempts = 0;
        while (true) {
            try {
                return repository.save(p);
            } catch (org.springframework.dao.DataIntegrityViolationException ex) {
                // likely unique constraint on identifier - retry with a new identifier
                attempts++;
                if (attempts >= MAX_CREATE_ATTEMPTS) {
                    throw new RuntimeException("Unable to persist patient after " + attempts + " attempts due to identifier conflicts", ex);
                }
                p.setIdentifier(java.util.UUID.randomUUID().toString());
                // loop and retry
            }
        }
    }

    public List<Patient> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Patient save(Patient entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Patient findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}