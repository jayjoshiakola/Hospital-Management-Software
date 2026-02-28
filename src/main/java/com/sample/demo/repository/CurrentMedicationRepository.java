package com.sample.demo.repository;

import com.sample.demo.entity.CurrentMedication;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CurrentMedicationRepository extends JpaRepository<CurrentMedication, Long> {
    List<CurrentMedication> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<CurrentMedication> findByIsDeletedFalse();
}
