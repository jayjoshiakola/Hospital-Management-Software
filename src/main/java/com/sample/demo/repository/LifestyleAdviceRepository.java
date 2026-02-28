package com.sample.demo.repository;

import com.sample.demo.entity.LifestyleAdvice;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LifestyleAdviceRepository extends JpaRepository<LifestyleAdvice, Long> {
    List<LifestyleAdvice> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<LifestyleAdvice> findByIsDeletedFalse();
}
