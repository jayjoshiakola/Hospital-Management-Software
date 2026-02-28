package com.sample.demo.repository;

import com.sample.demo.entity.InvestigationDone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvestigationDoneRepository extends JpaRepository<InvestigationDone, Long> {
    List<InvestigationDone> findByTextContainingIgnoreCaseAndIsDeletedFalse(String q);
    List<InvestigationDone> findByIsDeletedFalse();
}
