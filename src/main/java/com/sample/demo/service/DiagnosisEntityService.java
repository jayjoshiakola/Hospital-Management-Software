package com.sample.demo.service;

import com.sample.demo.entity.DiagnosisEntity;
import com.sample.demo.repository.DiagnosisEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiagnosisEntityService {

    @Autowired
    private DiagnosisEntityRepository repository;

    public List<DiagnosisEntity> findAll() {
        return repository.findAll();
    }

    public DiagnosisEntity save(DiagnosisEntity entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public DiagnosisEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}