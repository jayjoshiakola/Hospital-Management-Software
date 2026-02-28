package com.sample.demo.repository;

import com.sample.demo.entity.TypeOfDischarge;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeOfDischargeRepository extends JpaRepository<TypeOfDischarge, Long> {
    List<TypeOfDischarge> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<TypeOfDischarge> findByIsDeletedFalse();
}
