package com.sample.demo.dto;

import com.sample.demo.entity.ConditionAtAdmission;
import com.sample.demo.entity.ConditionAtDischarge;
import com.sample.demo.entity.OperationNote;
import com.sample.demo.entity.TreatmentGiven;
import com.sample.demo.entity.InvestigationDone;
import com.sample.demo.entity.TreatmentAtDischarge;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import lombok.Data;

@Data
public class IndoorAdmissionDto {
    private Long id;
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
    private PatientSummaryDto patient;
    private Set<ConditionAtAdmission> conditionAtAdmissions;
    private Set<ConditionAtDischarge> conditionAtDischarges;
    private Set<TreatmentGiven> treatmentGivens;
    private Set<OperationNote> operationNotes;
    private Set<InvestigationDone> investigationDones;
    private Set<TreatmentAtDischarge> treatmentAtDischarges;
}