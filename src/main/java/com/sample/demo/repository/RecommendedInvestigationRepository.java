package com.sample.demo.repository;

import com.sample.demo.entity.RecommendedInvestigation;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecommendedInvestigationRepository extends JpaRepository<RecommendedInvestigation, Long> {
    List<RecommendedInvestigation> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<RecommendedInvestigation> findByIsDeletedFalse();
}
