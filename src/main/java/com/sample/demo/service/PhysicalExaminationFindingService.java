package com.sample.demo.service;

import com.sample.demo.entity.PhysicalExaminationFinding;
import com.sample.demo.repository.PhysicalExaminationFindingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhysicalExaminationFindingService {

    @Autowired
    private PhysicalExaminationFindingRepository repository;

    public List<PhysicalExaminationFinding> findAll() {
        return repository.findAll();
    }

    public PhysicalExaminationFinding save(PhysicalExaminationFinding entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public PhysicalExaminationFinding findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}