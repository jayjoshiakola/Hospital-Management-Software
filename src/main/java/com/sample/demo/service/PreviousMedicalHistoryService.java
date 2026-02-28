package com.sample.demo.service;

import com.sample.demo.entity.PreviousMedicalHistory;
import com.sample.demo.repository.PreviousMedicalHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PreviousMedicalHistoryService {

    @Autowired
    private PreviousMedicalHistoryRepository repository;

    public List<PreviousMedicalHistory> findAll() {
        return repository.findAll();
    }

    public PreviousMedicalHistory save(PreviousMedicalHistory entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public PreviousMedicalHistory findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}