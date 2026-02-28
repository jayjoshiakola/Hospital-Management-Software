package com.sample.demo.service;

import com.sample.demo.entity.RecommendedInvestigation;
import com.sample.demo.repository.RecommendedInvestigationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendedInvestigationService {

    @Autowired
    private RecommendedInvestigationRepository repository;

    public List<RecommendedInvestigation> findAll() {
        return repository.findAll();
    }

    public RecommendedInvestigation save(RecommendedInvestigation entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public RecommendedInvestigation findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}