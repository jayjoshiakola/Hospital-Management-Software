package com.sample.demo.repository;

import com.sample.demo.entity.OperationNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OperationNoteRepository extends JpaRepository<OperationNote, Long> {
    List<OperationNote> findByTextContainingIgnoreCaseAndIsDeletedFalse(String text);
    List<OperationNote> findByIsDeletedFalse();
}
