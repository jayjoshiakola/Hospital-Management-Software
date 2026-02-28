package com.sample.demo.repository;

import com.sample.demo.entity.Patient;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByNameContainingIgnoreCaseAndIsDeletedFalseOrPhoneNumberContainingIgnoreCaseAndIsDeletedFalseOrCityContainingIgnoreCaseAndIsDeletedFalse(
	    String name, String phone, String city
    );

    Page<Patient> findByNameContainingIgnoreCaseAndIsDeletedFalseOrPhoneNumberContainingIgnoreCaseAndIsDeletedFalseOrCityContainingIgnoreCaseAndIsDeletedFalse(
	    String name,
	    String phone,
	    String city,
	    Pageable pageable
    );

    Page<Patient> findAllByIsDeletedFalse(Pageable pageable);

	boolean existsByIdentifier(String identifier);

	java.util.Optional<Patient> findByIdentifier(String identifier);
}
