package com.sample.demo.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndoorAdmissionListDto {
    private Long id;
    private LocalDate dateOfAdmission;
    private LocalDate dateOfDischarge;
    private String ward;
    private String roomNumber;
    private String admissionType;
    private String status;
    private PatientSummaryDto patient;
}
