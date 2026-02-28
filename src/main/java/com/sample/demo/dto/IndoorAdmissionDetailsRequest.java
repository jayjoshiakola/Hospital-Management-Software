package com.sample.demo.dto;

import java.time.LocalDate;
import java.util.Set;
import lombok.Data;

@Data
public class IndoorAdmissionDetailsRequest {
    private LocalDate dateOfAdmission;
    private LocalDate dateOfDischarge;
    private Set<Long> conditionAtAdmissionIds;
    private Set<Long> conditionAtDischargeIds;
    private Set<Long> treatmentGivenIds;
    private Set<Long> operationNoteIds;
    private Set<Long> investigationDoneIds;
    private Set<Long> treatmentAtDischargeIds;
}
