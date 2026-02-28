package com.sample.demo.repository;

import com.sample.demo.entity.DateOfDischarge;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DateOfDischargeRepository extends JpaRepository<DateOfDischarge, Long> {
    List<DateOfDischarge> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<DateOfDischarge> findByIsDeletedFalse();
}
