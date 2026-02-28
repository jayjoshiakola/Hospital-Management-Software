package com.sample.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

@Data
public class IndoorAdmissionCreateRequest {

    private Long patientId;

    private LocalDate dateOfAdmission;

    private LocalTime timeOfAdmission;

    private LocalDate dateOfDischarge;

    private String ward;
    private String roomNumber;
    private String bedNumber;
    private String admissionType;
    private String department;
    private String policyNumber;
    private BigDecimal advancePaymentAmount;
    private String guardianName;
    private String guardianContactNumber;
    private String modeOfArrival;
}
