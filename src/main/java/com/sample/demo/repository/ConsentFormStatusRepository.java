package com.sample.demo.repository;

import com.sample.demo.entity.ConsentFormStatus;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsentFormStatusRepository extends JpaRepository<ConsentFormStatus, Long> {
    List<ConsentFormStatus> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ConsentFormStatus> findByIsDeletedFalse();
}
