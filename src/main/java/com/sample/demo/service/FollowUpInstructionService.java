package com.sample.demo.service;

import com.sample.demo.entity.FollowUpInstruction;
import com.sample.demo.repository.FollowUpInstructionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FollowUpInstructionService {

    @Autowired
    private FollowUpInstructionRepository repository;

    public List<FollowUpInstruction> findAll() {
        return repository.findAll();
    }

    public FollowUpInstruction save(FollowUpInstruction entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public FollowUpInstruction findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}