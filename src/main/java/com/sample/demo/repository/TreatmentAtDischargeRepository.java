package com.sample.demo.repository;

import com.sample.demo.entity.TreatmentAtDischarge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TreatmentAtDischargeRepository extends JpaRepository<TreatmentAtDischarge, Long> {
    List<TreatmentAtDischarge> findByTextContainingIgnoreCaseAndIsDeletedFalse(String q);
    List<TreatmentAtDischarge> findByIsDeletedFalse();
}
