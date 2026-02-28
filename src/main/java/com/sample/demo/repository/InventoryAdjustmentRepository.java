package com.sample.demo.repository;

import com.sample.demo.entity.InventoryAdjustment;
import com.sample.demo.entity.InventoryItem;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustment, Long> {
    List<InventoryAdjustment> findByItemOrderByAdjustmentDateDesc(InventoryItem item);
    List<InventoryAdjustment> findByAdjustmentDateBetweenOrderByAdjustmentDateDesc(LocalDate from, LocalDate to);
}
