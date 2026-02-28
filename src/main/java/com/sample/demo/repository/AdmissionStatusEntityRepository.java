package com.sample.demo.repository;

import com.sample.demo.entity.AdmissionStatusEntity;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmissionStatusEntityRepository extends JpaRepository<AdmissionStatusEntity, Long> {
    List<AdmissionStatusEntity> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<AdmissionStatusEntity> findByIsDeletedFalse();
}
