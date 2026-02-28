package com.sample.demo.repository;

import com.sample.demo.entity.InventoryItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
	List<InventoryItem> findByDeletedFalseAndIsDeletedFalseOrderByCategoryAscNameAsc();
}
