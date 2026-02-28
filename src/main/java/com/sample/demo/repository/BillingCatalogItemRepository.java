package com.sample.demo.repository;

import com.sample.demo.entity.BillingCatalogItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillingCatalogItemRepository extends JpaRepository<BillingCatalogItem, Long> {
    List<BillingCatalogItem> findByNameContainingIgnoreCaseAndIsDeletedFalseOrderByNameAsc(String name);
    List<BillingCatalogItem> findTop20ByIsDeletedFalseOrderByCreatedAtDesc();
}
