package com.sample.demo.repository;

import com.sample.demo.entity.ConditionAtAdmission;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConditionAtAdmissionRepository extends JpaRepository<ConditionAtAdmission, Long> {
    List<ConditionAtAdmission> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ConditionAtAdmission> findByIsDeletedFalse();
}
