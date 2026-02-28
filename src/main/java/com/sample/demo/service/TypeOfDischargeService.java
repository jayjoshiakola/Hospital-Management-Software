package com.sample.demo.service;

import com.sample.demo.entity.TypeOfDischarge;
import com.sample.demo.repository.TypeOfDischargeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TypeOfDischargeService {

    @Autowired
    private TypeOfDischargeRepository repository;

    public List<TypeOfDischarge> findAll() {
        return repository.findAll();
    }

    public TypeOfDischarge save(TypeOfDischarge entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public TypeOfDischarge findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}