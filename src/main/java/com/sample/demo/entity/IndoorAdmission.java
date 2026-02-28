package com.sample.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "indoor_admissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndoorAdmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateOfAdmission;
    private LocalTime timeOfAdmission;
    private LocalDate dateOfDischarge;
    private String ward;
    private String roomNumber;
    private String bedNumber;
    private String admissionType; // Emergency / Elective
    private String department;
    private String policyNumber;
    private BigDecimal advancePaymentAmount;
    private String guardianName;
    private String guardianContactNumber;
    private String modeOfArrival; // Ambulance / Self / Referral

    @ManyToOne
    @JoinColumn(name = "patient_id")
    @JsonIgnoreProperties(value = {"appointments", "indoorAdmissions"})
    private Patient patient;
    @ManyToMany
    private Set<ConditionAtAdmission> conditionAtAdmissions;
    @ManyToMany
    private Set<DiagnosisOnAdmission> diagnosisOnAdmissions;
    @ManyToMany
    private Set<ReasonForAdmission> reasonForAdmissions;
    @ManyToMany
    private Set<PreviousMedicalHistory> previousMedicalHistorys;
    @ManyToMany
    private Set<CurrentMedication> currentMedications;
    @ManyToMany
    private Set<Allergy> allergys;
    @ManyToMany
    private Set<InsuranceProvider> insuranceProviders;
    @ManyToMany
    private Set<AdmissionNote> admissionNotes;
    @ManyToMany
    private Set<ConsentFormStatus> consentFormStatuss;
    @ManyToMany
    private Set<InitialVital> initialVitals;
    @ManyToMany
    private Set<AdmissionStatusEntity> admissionStatusEntitys;
    @ManyToMany
    private Set<ExpectedLengthOfStay> expectedLengthOfStays;
    @ManyToMany
    private Set<DateOfDischarge> dateOfDischarges;
    @ManyToMany
    private Set<ConditionAtDischarge> conditionAtDischarges;
    @ManyToMany
    private Set<TypeOfDischarge> typeOfDischarges;
    @ManyToMany
    private Set<TreatmentGiven> treatmentGivens;
    @ManyToMany
    private Set<OperationNote> operationNotes;
    @ManyToMany
    private Set<InvestigationDone> investigationDones;
    @ManyToMany
    private Set<TreatmentAtDischarge> treatmentAtDischarges;

    @Builder.Default
    @jakarta.persistence.Column(name = "isDeleted")
    private boolean isDeleted = false;
    @Builder.Default
    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

}