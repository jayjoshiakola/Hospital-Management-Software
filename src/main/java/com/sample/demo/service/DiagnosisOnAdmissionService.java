package com.sample.demo.service;

import com.sample.demo.entity.DiagnosisOnAdmission;
import com.sample.demo.repository.DiagnosisOnAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiagnosisOnAdmissionService {

    @Autowired
    private DiagnosisOnAdmissionRepository repository;

    public List<DiagnosisOnAdmission> findAll() {
        return repository.findAll();
    }

    public DiagnosisOnAdmission save(DiagnosisOnAdmission entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public DiagnosisOnAdmission findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}