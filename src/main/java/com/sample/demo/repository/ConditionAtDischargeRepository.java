package com.sample.demo.repository;

import com.sample.demo.entity.ConditionAtDischarge;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConditionAtDischargeRepository extends JpaRepository<ConditionAtDischarge, Long> {
    List<ConditionAtDischarge> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ConditionAtDischarge> findByIsDeletedFalse();
}
