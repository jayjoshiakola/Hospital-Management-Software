package com.sample.demo.repository;

import com.sample.demo.entity.ExpectedLengthOfStay;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpectedLengthOfStayRepository extends JpaRepository<ExpectedLengthOfStay, Long> {
    List<ExpectedLengthOfStay> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ExpectedLengthOfStay> findByIsDeletedFalse();
}
