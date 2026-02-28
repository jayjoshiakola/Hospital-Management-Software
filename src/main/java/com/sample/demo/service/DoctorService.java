package com.sample.demo.service;

import com.sample.demo.entity.Doctor;
import com.sample.demo.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository repository;

    public List<Doctor> findAll() {
        return repository.findAll();
    }

    public Doctor save(Doctor entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Doctor findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}