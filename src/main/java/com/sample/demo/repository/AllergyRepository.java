package com.sample.demo.repository;

import com.sample.demo.entity.Allergy;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AllergyRepository extends JpaRepository<Allergy, Long> {
    List<Allergy> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<Allergy> findByIsDeletedFalse();
}
