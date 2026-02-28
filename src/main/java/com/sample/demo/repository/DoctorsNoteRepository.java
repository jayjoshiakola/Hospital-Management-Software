package com.sample.demo.repository;

import com.sample.demo.entity.DoctorsNote;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorsNoteRepository extends JpaRepository<DoctorsNote, Long> {
    List<DoctorsNote> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<DoctorsNote> findByIsDeletedFalse();
}
