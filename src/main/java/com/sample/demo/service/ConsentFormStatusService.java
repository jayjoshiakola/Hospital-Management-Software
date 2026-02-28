package com.sample.demo.service;

import com.sample.demo.entity.ConsentFormStatus;
import com.sample.demo.repository.ConsentFormStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsentFormStatusService {

    @Autowired
    private ConsentFormStatusRepository repository;

    public List<ConsentFormStatus> findAll() {
        return repository.findAll();
    }

    public ConsentFormStatus save(ConsentFormStatus entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ConsentFormStatus findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}