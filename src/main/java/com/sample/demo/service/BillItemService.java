package com.sample.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sample.demo.entity.Bill;
import com.sample.demo.entity.BillItem;
import com.sample.demo.repository.BillItemRepository;

@Service
public class BillItemService {

    @Autowired
    private BillItemRepository repository;

    public List<BillItem> findAll() {
        return repository.findAll();
    }

    public BillItem save(BillItem entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public BillItem findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}