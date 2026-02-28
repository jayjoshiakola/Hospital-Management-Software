package com.sample.demo.repository;

import com.sample.demo.entity.PatientAppointment;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientAppointmentRepository extends JpaRepository<PatientAppointment, Long> {
	 List<PatientAppointment> findByPatientId(Long patientId);

	 // Only appointments for non-deleted patients
	 List<PatientAppointment> findByPatient_IsDeletedFalse();
	 Page<PatientAppointment> findByPatient_IsDeletedFalse(Pageable pageable);

	 List<PatientAppointment> findByCreatedAtBetweenAndPatient_IsDeletedFalse(LocalDateTime start, LocalDateTime end);

	 Page<PatientAppointment> findByCreatedAtBetweenAndPatient_IsDeletedFalse(LocalDateTime start, LocalDateTime end, Pageable pageable);

	 List<PatientAppointment> findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalse(String patientName, String bloodPressure);

	 Page<PatientAppointment> findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalse(String patientName, String bloodPressure, Pageable pageable);

	 List<PatientAppointment> findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalseOrWeightIsGreaterThanEqualAndWeightIsLessThanEqualAndPatient_IsDeletedFalse(
	        String patientName,
	        String bloodPressure,
	        java.math.BigDecimal minWeight,
	        java.math.BigDecimal maxWeight
	);

	 Page<PatientAppointment> findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalseOrWeightIsGreaterThanEqualAndWeightIsLessThanEqualAndPatient_IsDeletedFalse(
	        String patientName,
	        String bloodPressure,
	        java.math.BigDecimal minWeight,
	        java.math.BigDecimal maxWeight,
	        Pageable pageable
	);
}
