package com.sample.demo.repository;

import com.sample.demo.entity.Bill;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
	List<Bill> findByPatientIdOrderByDateDesc(Long patientId);
	Page<Bill> findByPatient_NameContainingIgnoreCase(String name, Pageable pageable);
}
