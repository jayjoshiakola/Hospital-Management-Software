package com.sample.demo.repository;

import com.sample.demo.entity.FollowUpInstruction;import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FollowUpInstructionRepository extends JpaRepository<FollowUpInstruction, Long> {
    List<FollowUpInstruction> findByTextContainingIgnoreCaseAndIsDeletedFalse(String query);
    List<FollowUpInstruction> findByIsDeletedFalse();
}
