package com.sample.demo.service;

import com.sample.demo.entity.ProvisionalDiagnosis;
import com.sample.demo.repository.ProvisionalDiagnosisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProvisionalDiagnosisService {

    @Autowired
    private ProvisionalDiagnosisRepository repository;

    public List<ProvisionalDiagnosis> findAll() {
        return repository.findAll();
    }

    public ProvisionalDiagnosis save(ProvisionalDiagnosis entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ProvisionalDiagnosis findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}