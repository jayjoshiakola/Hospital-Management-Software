package com.sample.demo.repository;

import com.sample.demo.entity.FamilyHistoryEvent;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyHistoryEventRepository extends JpaRepository<FamilyHistoryEvent, Long> {
    List<FamilyHistoryEvent> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<FamilyHistoryEvent> findByIsDeletedFalse();
}
