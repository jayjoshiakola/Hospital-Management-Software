package com.sample.demo.service;

import com.sample.demo.entity.InventoryAdjustment;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.repository.InventoryAdjustmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryAdjustmentService {

    @Autowired
    private InventoryAdjustmentRepository adjustmentRepository;

    @Autowired
    private InventoryItemService itemService;

    @Transactional
    public InventoryAdjustment recordAdjustment(InventoryItem item, int quantityChange, InventoryAdjustment.AdjustmentType type,
        String reason, String recordedBy, LocalDate date) {
        InventoryAdjustment adjustment = InventoryAdjustment.builder()
            .item(item)
            .quantityChange(quantityChange)
            .type(type)
            .reason(reason)
            .recordedBy(recordedBy)
            .adjustmentDate(date == null ? LocalDate.now() : date)
            .build();

        if (quantityChange != 0) {
            itemService.adjustStock(item, quantityChange);
        }
        return adjustmentRepository.save(adjustment);
    }

    public List<InventoryAdjustment> recentAdjustments(LocalDate from, LocalDate to) {
        return adjustmentRepository.findByAdjustmentDateBetweenOrderByAdjustmentDateDesc(from, to);
    }

    public List<InventoryAdjustment> forItem(InventoryItem item) {
        return adjustmentRepository.findByItemOrderByAdjustmentDateDesc(item);
    }
}
