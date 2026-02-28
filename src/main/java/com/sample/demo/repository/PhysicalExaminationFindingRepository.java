package com.sample.demo.repository;

import com.sample.demo.entity.PhysicalExaminationFinding;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhysicalExaminationFindingRepository extends JpaRepository<PhysicalExaminationFinding, Long> {
    List<PhysicalExaminationFinding> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<PhysicalExaminationFinding> findByIsDeletedFalse();
}
