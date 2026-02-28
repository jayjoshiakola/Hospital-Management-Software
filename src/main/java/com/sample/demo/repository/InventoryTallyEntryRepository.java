package com.sample.demo.repository;

import com.sample.demo.entity.InventoryItem;
import com.sample.demo.entity.InventoryTallyEntry;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTallyEntryRepository extends JpaRepository<InventoryTallyEntry, Long> {
    List<InventoryTallyEntry> findByItemOrderByTallyDateDesc(InventoryItem item);
    List<InventoryTallyEntry> findByTallyDateBetweenOrderByTallyDateDesc(LocalDate from, LocalDate to);
}
