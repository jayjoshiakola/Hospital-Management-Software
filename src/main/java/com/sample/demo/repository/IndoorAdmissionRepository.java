package com.sample.demo.repository;

import com.sample.demo.entity.IndoorAdmission;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndoorAdmissionRepository extends JpaRepository<IndoorAdmission, Long> {
	List<IndoorAdmission> findByPatientId(Long patientId);

	Page<IndoorAdmission> findByPatient_NameContainingIgnoreCase(String name, Pageable pageable);
}
