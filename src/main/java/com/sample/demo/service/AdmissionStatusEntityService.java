package com.sample.demo.service;

import com.sample.demo.entity.AdmissionStatusEntity;
import com.sample.demo.repository.AdmissionStatusEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdmissionStatusEntityService {

    @Autowired
    private AdmissionStatusEntityRepository repository;

    public List<AdmissionStatusEntity> findAll() {
        return repository.findAll();
    }

    public AdmissionStatusEntity save(AdmissionStatusEntity entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public AdmissionStatusEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}