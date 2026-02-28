package com.sample.demo.service;

import com.sample.demo.entity.InventoryItem;
import com.sample.demo.entity.InventoryTallyEntry;
import com.sample.demo.repository.InventoryTallyEntryRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryTallyService {

    @Autowired
    private InventoryTallyEntryRepository repository;

    @Autowired
    private InventoryItemService itemService;

    @Transactional
    public InventoryTallyEntry recordTally(InventoryItem item, int countedQuantity, String notes, String recordedBy, LocalDate date) {
        int variance = countedQuantity - item.getStock();
        InventoryTallyEntry entry = InventoryTallyEntry.builder()
            .item(item)
            .tallyDate(date == null ? LocalDate.now() : date)
            .countedQuantity(countedQuantity)
            .variance(variance)
            .notes(notes)
            .recordedBy(recordedBy)
            .build();
        itemService.applyTally(item, countedQuantity, entry.getTallyDate());
        return repository.save(entry);
    }

    public List<InventoryTallyEntry> recentTallies(LocalDate from, LocalDate to) {
        return repository.findByTallyDateBetweenOrderByTallyDateDesc(from, to);
    }

    public List<InventoryTallyEntry> forItem(InventoryItem item) {
        return repository.findByItemOrderByTallyDateDesc(item);
    }
}
