package com.sample.demo.repository;

import com.sample.demo.entity.DiagnosisOnAdmission;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiagnosisOnAdmissionRepository extends JpaRepository<DiagnosisOnAdmission, Long> {
    List<DiagnosisOnAdmission> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<DiagnosisOnAdmission> findByIsDeletedFalse();
}
