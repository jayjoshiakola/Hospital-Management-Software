package com.sample.demo.service;

import com.sample.demo.entity.InventoryItem;
import com.sample.demo.repository.InventoryItemRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryItemService {

    @Autowired
    private InventoryItemRepository repository;

    public List<InventoryItem> findAll() {
        return repository.findAll();
    }

    public List<InventoryItem> findActive() {
        return repository.findByDeletedFalseAndIsDeletedFalseOrderByCategoryAscNameAsc();
    }

    public Optional<InventoryItem> findOptional(Long id) {
        return repository.findById(id);
    }

    public InventoryItem save(InventoryItem entity) {
        return repository.save(entity);
    }

    @Transactional
    public InventoryItem createOrUpdate(InventoryItem item) {
        return repository.save(item);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public InventoryItem findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public void adjustStock(InventoryItem item, int delta) {
        item.adjustStock(delta);
        repository.save(item);
    }

    @Transactional
    public InventoryItem applyTally(InventoryItem item, int countedQuantity, LocalDate tallyDate) {
        item.applyTally(countedQuantity, tallyDate);
        return repository.save(item);
    }
}