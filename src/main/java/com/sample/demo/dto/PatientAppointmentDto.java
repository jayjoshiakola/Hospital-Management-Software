package com.sample.demo.dto;

    import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import com.sample.demo.entity.Allergy;
import com.sample.demo.entity.ChiefComplaint;
import com.sample.demo.entity.CurrentMedication;
import com.sample.demo.entity.DiagnosisEntity;
import com.sample.demo.entity.DoctorsNote;
import com.sample.demo.entity.DurationOfSymptom;
import com.sample.demo.entity.FamilyHistoryEvent;
import com.sample.demo.entity.FollowUpInstruction;
import com.sample.demo.entity.LifestyleAdvice;
import com.sample.demo.entity.MedicalHistoryEvent;
import com.sample.demo.entity.Patient;
import com.sample.demo.entity.PhysicalExaminationFinding;
import com.sample.demo.entity.PrescribedMedication;
import com.sample.demo.entity.PresentingSymptom;
import com.sample.demo.entity.ProvisionalDiagnosis;
import com.sample.demo.entity.RecommendedInvestigation;
import com.sample.demo.entity.SurgicalHistoryEvent;
import com.sample.demo.entity.TreatmentPlan;

import lombok.Data;

    @Data
    public class PatientAppointmentDto {
private Long id;
private String bloodPressure;
private BigDecimal weight;
private LocalDateTime createdAt;
private String status;
private Patient patient;
private Set<ChiefComplaint> chiefComplaints;
private Set<PresentingSymptom> presentingSymptoms;
private Set<DurationOfSymptom> durationOfSymptoms;
private Set<MedicalHistoryEvent> medicalHistoryEvents;
private Set<SurgicalHistoryEvent> surgicalHistoryEvents;
private Set<FamilyHistoryEvent> familyHistoryEvents;
private Set<Allergy> allergys;
private Set<CurrentMedication> currentMedications;
private Set<PhysicalExaminationFinding> physicalExaminationFindings;
private Set<ProvisionalDiagnosis> provisionalDiagnosiss;
private Set<RecommendedInvestigation> recommendedInvestigations;
private Set<DiagnosisEntity> diagnosisEntitys;
private Set<TreatmentPlan> treatmentPlans;
private Set<PrescribedMedication> prescribedMedications;
private Set<FollowUpInstruction> followUpInstructions;
private Set<LifestyleAdvice> lifestyleAdvices;
private Set<DoctorsNote> doctorsNotes;
private boolean deleted;
    }