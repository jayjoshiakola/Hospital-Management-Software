package com.sample.demo.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class PatientDto {
	private Long id;
	private String identifier;
	private String name;
	private LocalDate dateOfBirth;
	private String address;
	private String city;
	private String phoneNumber;
	private Integer age;
	private String gender;
	private List<PatientAppointmentDto> appointments;
	private List<IndoorAdmissionListDto> indoorAdmissions;
	private List<BillSummaryDto> bills;
	private boolean deleted;
}