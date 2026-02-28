package com.sample.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sample.demo.dto.PatientAppointmentUpdateRequest;
import com.sample.demo.entity.PatientAppointment;
import com.sample.demo.repository.AllergyRepository;
import com.sample.demo.repository.ChiefComplaintRepository;
import com.sample.demo.repository.CurrentMedicationRepository;
import com.sample.demo.repository.DiagnosisEntityRepository;
import com.sample.demo.repository.DoctorsNoteRepository;
import com.sample.demo.repository.DurationOfSymptomRepository;
import com.sample.demo.repository.FamilyHistoryEventRepository;
import com.sample.demo.repository.FollowUpInstructionRepository;
import com.sample.demo.repository.LifestyleAdviceRepository;
import com.sample.demo.repository.MedicalHistoryEventRepository;
import com.sample.demo.repository.PatientAppointmentRepository;
import com.sample.demo.repository.PhysicalExaminationFindingRepository;
import com.sample.demo.repository.PrescribedMedicationRepository;
import com.sample.demo.repository.PresentingSymptomRepository;
import com.sample.demo.repository.ProvisionalDiagnosisRepository;
import com.sample.demo.repository.RecommendedInvestigationRepository;
import com.sample.demo.repository.SurgicalHistoryEventRepository;
import com.sample.demo.repository.TreatmentPlanRepository;

@Service
public class PatientAppointmentService {

    @Autowired
    private PatientAppointmentRepository repository;

    @Autowired
    private ChiefComplaintRepository chiefComplaintRepository;

    @Autowired
    private PresentingSymptomRepository presentingSymptomRepository;

    @Autowired
    private DurationOfSymptomRepository durationOfSymptomRepository;

    @Autowired
    private MedicalHistoryEventRepository medicalHistoryEventRepository;

    @Autowired
    private SurgicalHistoryEventRepository surgicalHistoryEventRepository;

    @Autowired
    private FamilyHistoryEventRepository familyHistoryEventRepository;

    @Autowired
    private AllergyRepository allergyRepository;

    @Autowired
    private CurrentMedicationRepository currentMedicationRepository;

    @Autowired
    private PhysicalExaminationFindingRepository physicalExaminationFindingRepository;

    @Autowired
    private ProvisionalDiagnosisRepository provisionalDiagnosisRepository;

    @Autowired
    private RecommendedInvestigationRepository recommendedInvestigationRepository;

    @Autowired
    private DiagnosisEntityRepository diagnosisEntityRepository;

    @Autowired
    private TreatmentPlanRepository treatmentPlanRepository;

    @Autowired
    private PrescribedMedicationRepository prescribedMedicationRepository;

    @Autowired
    private FollowUpInstructionRepository followUpInstructionRepository;

    @Autowired
    private LifestyleAdviceRepository lifestyleAdviceRepository;

    @Autowired
    private DoctorsNoteRepository doctorsNoteRepository;

    public List<PatientAppointment> findAll() {
        // Only appointments where patient is not deleted
        return sortAppointments(repository.findByPatient_IsDeletedFalse());
    }

    public Page<PatientAppointment> findAll(Pageable pageable) {
        // Only appointments where patient is not deleted
        return repository.findByPatient_IsDeletedFalse(applyDefaultSort(pageable));
    }

    public List<PatientAppointment> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }

        String trimmed = query.trim();

        // Try numeric search for weight (range around entered value)
        try {
            BigDecimal weight = new BigDecimal(trimmed);
            BigDecimal tolerance = BigDecimal.valueOf(0.5);
            return sortAppointments(repository.findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalseOrWeightIsGreaterThanEqualAndWeightIsLessThanEqualAndPatient_IsDeletedFalse(
                trimmed,
                trimmed,
                weight.subtract(tolerance),
                weight.add(tolerance)
            ));
        } catch (NumberFormatException ignored) {
            // Not a number; fall back to text search
        }

        return sortAppointments(repository.findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalse(trimmed, trimmed));
    }

    public Page<PatientAppointment> search(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return findAll(pageable);
        }

        String trimmed = query.trim();
        Pageable sorted = applyDefaultSort(pageable);

        try {
            BigDecimal weight = new BigDecimal(trimmed);
            BigDecimal tolerance = BigDecimal.valueOf(0.5);
            return repository.findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalseOrWeightIsGreaterThanEqualAndWeightIsLessThanEqualAndPatient_IsDeletedFalse(
                trimmed,
                trimmed,
                weight.subtract(tolerance),
                weight.add(tolerance),
                sorted
            );
        } catch (NumberFormatException ignored) {
            // Not a number; fall back to text search
        }

        return repository.findByPatient_NameContainingIgnoreCaseAndPatient_IsDeletedFalseOrBloodPressureContainingIgnoreCaseAndPatient_IsDeletedFalse(trimmed, trimmed, sorted);
    }

    public PatientAppointment save(PatientAppointment entity) {
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        return repository.save(entity);
    }

    public List<PatientAppointment> findAppointmentsOn(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay().minusNanos(1);
        return sortAppointments(repository.findByCreatedAtBetweenAndPatient_IsDeletedFalse(startOfDay, endOfDay));
    }

    public Page<PatientAppointment> findAppointmentsOn(LocalDate date, Pageable pageable) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay().minusNanos(1);
        return repository.findByCreatedAtBetweenAndPatient_IsDeletedFalse(startOfDay, endOfDay, applyDefaultSort(pageable));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public PatientAppointment findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public PatientAppointment updateClinicalDetails(Long id, PatientAppointmentUpdateRequest request) {
        PatientAppointment appointment = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + id));

        if (request.getBloodPressure() != null) {
            appointment.setBloodPressure(request.getBloodPressure());
        }
        if (request.getWeight() != null) {
            appointment.setWeight(request.getWeight());
        }

        appointment.setChiefComplaints(loadEntities(request.getChiefComplaintIds(), chiefComplaintRepository));
        appointment.setPresentingSymptoms(loadEntities(request.getPresentingSymptomIds(), presentingSymptomRepository));
        appointment.setDurationOfSymptoms(loadEntities(request.getDurationOfSymptomIds(), durationOfSymptomRepository));
        appointment.setMedicalHistoryEvents(loadEntities(request.getMedicalHistoryEventIds(), medicalHistoryEventRepository));
        appointment.setSurgicalHistoryEvents(loadEntities(request.getSurgicalHistoryEventIds(), surgicalHistoryEventRepository));
        appointment.setFamilyHistoryEvents(loadEntities(request.getFamilyHistoryEventIds(), familyHistoryEventRepository));
        appointment.setAllergys(loadEntities(request.getAllergyIds(), allergyRepository));
        appointment.setCurrentMedications(loadEntities(request.getCurrentMedicationIds(), currentMedicationRepository));
        appointment.setPhysicalExaminationFindings(loadEntities(request.getPhysicalExaminationFindingIds(), physicalExaminationFindingRepository));
        appointment.setProvisionalDiagnosiss(loadEntities(request.getProvisionalDiagnosisIds(), provisionalDiagnosisRepository));
        appointment.setRecommendedInvestigations(loadEntities(request.getRecommendedInvestigationIds(), recommendedInvestigationRepository));
        appointment.setDiagnosisEntitys(loadEntities(request.getDiagnosisEntityIds(), diagnosisEntityRepository));
        appointment.setTreatmentPlans(loadEntities(request.getTreatmentPlanIds(), treatmentPlanRepository));
        appointment.setPrescribedMedications(loadEntities(request.getPrescribedMedicationIds(), prescribedMedicationRepository));
        appointment.setFollowUpInstructions(loadEntities(request.getFollowUpInstructionIds(), followUpInstructionRepository));
        appointment.setLifestyleAdvices(loadEntities(request.getLifestyleAdviceIds(), lifestyleAdviceRepository));
        appointment.setDoctorsNotes(loadEntities(request.getDoctorsNoteIds(), doctorsNoteRepository));

        return repository.save(appointment);
    }

    private <T> Set<T> loadEntities(Set<Long> ids, JpaRepository<T, Long> repository) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        return new LinkedHashSet<>(repository.findAllById(ids));
    }

    private List<PatientAppointment> sortAppointments(List<PatientAppointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            return appointments;
        }

        Comparator<PatientAppointment> comparator =
            Comparator.comparing(PatientAppointment::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                      .thenComparing(PatientAppointment::getId, Comparator.nullsLast(Comparator.reverseOrder()));

        return appointments.stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    private Pageable applyDefaultSort(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 10, defaultSort());
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), defaultSort());
    }

    private Sort defaultSort() {
        return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    }
}