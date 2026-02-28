package com.sample.demo.dto;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Data;

@Data
public class PatientAppointmentUpdateRequest {
    private String bloodPressure;
    private BigDecimal weight;

    private Set<Long> chiefComplaintIds = new LinkedHashSet<>();
    private Set<Long> presentingSymptomIds = new LinkedHashSet<>();
    private Set<Long> durationOfSymptomIds = new LinkedHashSet<>();
    private Set<Long> medicalHistoryEventIds = new LinkedHashSet<>();
    private Set<Long> surgicalHistoryEventIds = new LinkedHashSet<>();
    private Set<Long> familyHistoryEventIds = new LinkedHashSet<>();
    private Set<Long> allergyIds = new LinkedHashSet<>();
    private Set<Long> currentMedicationIds = new LinkedHashSet<>();
    private Set<Long> physicalExaminationFindingIds = new LinkedHashSet<>();
    private Set<Long> provisionalDiagnosisIds = new LinkedHashSet<>();
    private Set<Long> recommendedInvestigationIds = new LinkedHashSet<>();
    private Set<Long> diagnosisEntityIds = new LinkedHashSet<>();
    private Set<Long> treatmentPlanIds = new LinkedHashSet<>();
    private Set<Long> prescribedMedicationIds = new LinkedHashSet<>();
    private Set<Long> followUpInstructionIds = new LinkedHashSet<>();
    private Set<Long> lifestyleAdviceIds = new LinkedHashSet<>();
    private Set<Long> doctorsNoteIds = new LinkedHashSet<>();
}
