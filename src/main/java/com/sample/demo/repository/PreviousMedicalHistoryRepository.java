package com.sample.demo.repository;

import com.sample.demo.entity.PreviousMedicalHistory;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PreviousMedicalHistoryRepository extends JpaRepository<PreviousMedicalHistory, Long> {
    List<PreviousMedicalHistory> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<PreviousMedicalHistory> findByIsDeletedFalse();
}
