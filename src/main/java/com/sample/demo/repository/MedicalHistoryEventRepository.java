package com.sample.demo.repository;

import com.sample.demo.entity.MedicalHistoryEvent;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalHistoryEventRepository extends JpaRepository<MedicalHistoryEvent, Long> {
    List<MedicalHistoryEvent> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<MedicalHistoryEvent> findByIsDeletedFalse();
}
