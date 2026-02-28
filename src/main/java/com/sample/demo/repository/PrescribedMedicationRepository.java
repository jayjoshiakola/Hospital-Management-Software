package com.sample.demo.repository;

import com.sample.demo.entity.PrescribedMedication;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrescribedMedicationRepository extends JpaRepository<PrescribedMedication, Long> {
    List<PrescribedMedication> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<PrescribedMedication> findByIsDeletedFalse();
}
