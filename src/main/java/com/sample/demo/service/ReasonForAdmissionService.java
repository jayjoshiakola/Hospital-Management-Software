package com.sample.demo.service;

import com.sample.demo.entity.ReasonForAdmission;
import com.sample.demo.repository.ReasonForAdmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReasonForAdmissionService {

    @Autowired
    private ReasonForAdmissionRepository repository;

    public List<ReasonForAdmission> findAll() {
        return repository.findAll();
    }

    public ReasonForAdmission save(ReasonForAdmission entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ReasonForAdmission findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}