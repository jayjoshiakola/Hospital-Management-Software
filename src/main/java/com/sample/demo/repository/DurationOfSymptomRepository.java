package com.sample.demo.repository;

import com.sample.demo.entity.DurationOfSymptom;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DurationOfSymptomRepository extends JpaRepository<DurationOfSymptom, Long> {
    List<DurationOfSymptom> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<DurationOfSymptom> findByIsDeletedFalse();
}
