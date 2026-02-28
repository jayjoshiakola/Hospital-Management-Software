package com.sample.demo.repository;

import com.sample.demo.entity.PresentingSymptom;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PresentingSymptomRepository extends JpaRepository<PresentingSymptom, Long> {
    List<PresentingSymptom> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<PresentingSymptom> findByIsDeletedFalse();
}
