package com.sample.demo.repository;

import com.sample.demo.entity.TreatmentGiven;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TreatmentGivenRepository extends JpaRepository<TreatmentGiven, Long> {
    List<TreatmentGiven> findByTextContainingIgnoreCaseAndIsDeletedFalse(String text);
    List<TreatmentGiven> findByIsDeletedFalse();
}
