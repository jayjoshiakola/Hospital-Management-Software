package com.sample.demo.service;

import com.sample.demo.entity.AdmissionNote;
import com.sample.demo.repository.AdmissionNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdmissionNoteService {

    @Autowired
    private AdmissionNoteRepository repository;

    public List<AdmissionNote> findAll() {
        return repository.findAll();
    }

    public AdmissionNote save(AdmissionNote entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public AdmissionNote findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}