package com.sample.demo.service;

import com.sample.demo.entity.ChiefComplaint;
import com.sample.demo.repository.ChiefComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChiefComplaintService {

    @Autowired
    private ChiefComplaintRepository repository;

    public List<ChiefComplaint> findAll() {
        return repository.findAll();
    }

    public ChiefComplaint save(ChiefComplaint entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public ChiefComplaint findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}