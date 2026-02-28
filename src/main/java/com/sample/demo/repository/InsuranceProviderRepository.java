package com.sample.demo.repository;

import com.sample.demo.entity.InsuranceProvider;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceProviderRepository extends JpaRepository<InsuranceProvider, Long> {
    List<InsuranceProvider> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<InsuranceProvider> findByIsDeletedFalse();
}
