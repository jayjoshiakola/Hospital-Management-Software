package com.sample.demo.service;

import com.sample.demo.entity.DoctorsNote;
import com.sample.demo.repository.DoctorsNoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorsNoteService {

    @Autowired
    private DoctorsNoteRepository repository;

    public List<DoctorsNote> findAll() {
        return repository.findAll();
    }

    public DoctorsNote save(DoctorsNote entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public DoctorsNote findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}