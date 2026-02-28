package com.sample.demo.service;

import com.sample.demo.entity.TreatmentPlan;
import com.sample.demo.repository.TreatmentPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TreatmentPlanService {

    @Autowired
    private TreatmentPlanRepository repository;

    public List<TreatmentPlan> findAll() {
        return repository.findAll();
    }

    public TreatmentPlan save(TreatmentPlan entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public TreatmentPlan findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}