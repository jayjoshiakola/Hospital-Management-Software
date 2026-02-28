package com.sample.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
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
import lombok.ToString;

@Entity
@Table(name = "patient_appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "patient")

public class PatientAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bloodPressure;
    private BigDecimal weight; // in kg

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    @JsonIgnoreProperties(value = {"appointments", "indoorAdmissions"})
    private Patient patient;
    @ManyToMany
    private Set<ChiefComplaint> chiefComplaints;
    @ManyToMany
    private Set<PresentingSymptom> presentingSymptoms;
    @ManyToMany
    private Set<DurationOfSymptom> durationOfSymptoms;
    @ManyToMany
    private Set<MedicalHistoryEvent> medicalHistoryEvents;
    @ManyToMany
    private Set<SurgicalHistoryEvent> surgicalHistoryEvents;
    @ManyToMany
    private Set<FamilyHistoryEvent> familyHistoryEvents;
    @ManyToMany
    private Set<Allergy> allergys;
    @ManyToMany
    private Set<CurrentMedication> currentMedications;
    @ManyToMany
    private Set<PhysicalExaminationFinding> physicalExaminationFindings;
    @ManyToMany
    private Set<ProvisionalDiagnosis> provisionalDiagnosiss;
    @ManyToMany
    private Set<RecommendedInvestigation> recommendedInvestigations;
    @ManyToMany
    private Set<DiagnosisEntity> diagnosisEntitys;
    @ManyToMany
    private Set<TreatmentPlan> treatmentPlans;
    @ManyToMany
    private Set<PrescribedMedication> prescribedMedications;
    @ManyToMany
    private Set<FollowUpInstruction> followUpInstructions;
    @ManyToMany
    private Set<LifestyleAdvice> lifestyleAdvices;
    @ManyToMany
    private Set<DoctorsNote> doctorsNotes;

    @Builder.Default
    @jakarta.persistence.Column(name = "isDeleted")
    private boolean isDeleted = false;
    @Builder.Default
    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

}