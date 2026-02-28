package com.sample.demo.repository;

import com.sample.demo.entity.DiagnosisEntity;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiagnosisEntityRepository extends JpaRepository<DiagnosisEntity, Long> {
    List<DiagnosisEntity> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<DiagnosisEntity> findByIsDeletedFalse();
}
