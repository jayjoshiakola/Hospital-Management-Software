package com.sample.demo.repository;

import com.sample.demo.entity.ReasonForAdmission;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReasonForAdmissionRepository extends JpaRepository<ReasonForAdmission, Long> {
    List<ReasonForAdmission> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ReasonForAdmission> findByIsDeletedFalse();
}
