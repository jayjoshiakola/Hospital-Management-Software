package com.sample.demo.repository;

import com.sample.demo.entity.TreatmentPlan;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TreatmentPlanRepository extends JpaRepository<TreatmentPlan, Long> {
    List<TreatmentPlan> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<TreatmentPlan> findByIsDeletedFalse();
}
