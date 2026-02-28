package com.sample.demo.repository;

import com.sample.demo.entity.ProvisionalDiagnosis;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProvisionalDiagnosisRepository extends JpaRepository<ProvisionalDiagnosis, Long> {
    List<ProvisionalDiagnosis> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ProvisionalDiagnosis> findByIsDeletedFalse();
}
