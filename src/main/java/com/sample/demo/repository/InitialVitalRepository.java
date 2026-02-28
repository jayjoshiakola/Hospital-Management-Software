package com.sample.demo.repository;

import com.sample.demo.entity.InitialVital;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InitialVitalRepository extends JpaRepository<InitialVital, Long> {
    List<InitialVital> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<InitialVital> findByIsDeletedFalse();
}
