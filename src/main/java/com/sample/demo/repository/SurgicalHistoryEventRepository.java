package com.sample.demo.repository;

import com.sample.demo.entity.SurgicalHistoryEvent;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurgicalHistoryEventRepository extends JpaRepository<SurgicalHistoryEvent, Long> {
    List<SurgicalHistoryEvent> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<SurgicalHistoryEvent> findByIsDeletedFalse();
}
