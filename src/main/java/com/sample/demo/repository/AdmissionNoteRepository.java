package com.sample.demo.repository;

import com.sample.demo.entity.AdmissionNote;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmissionNoteRepository extends JpaRepository<AdmissionNote, Long> {
    List<AdmissionNote> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<AdmissionNote> findByIsDeletedFalse();
}
