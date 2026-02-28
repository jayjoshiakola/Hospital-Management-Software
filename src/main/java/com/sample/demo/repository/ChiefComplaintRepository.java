package com.sample.demo.repository;

import com.sample.demo.entity.ChiefComplaint;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChiefComplaintRepository extends JpaRepository<ChiefComplaint, Long> {
    List<ChiefComplaint> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<ChiefComplaint> findByIsDeletedFalse();
}
