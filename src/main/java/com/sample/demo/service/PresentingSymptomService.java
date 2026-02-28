package com.sample.demo.service;

import com.sample.demo.entity.PresentingSymptom;
import com.sample.demo.repository.PresentingSymptomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PresentingSymptomService {

    @Autowired
    private PresentingSymptomRepository repository;

    public List<PresentingSymptom> findAll() {
        return repository.findAll();
    }

    public PresentingSymptom save(PresentingSymptom entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public PresentingSymptom findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}