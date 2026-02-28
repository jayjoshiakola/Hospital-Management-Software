package com.sample.demo.service;

import com.sample.demo.dto.IndoorAdmissionCreateRequest;
import com.sample.demo.dto.IndoorAdmissionDetailsRequest;
import com.sample.demo.dto.IndoorAdmissionDto;
import com.sample.demo.dto.IndoorAdmissionListDto;
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.dto.PatientSummaryDto;
import com.sample.demo.entity.IndoorAdmission;
import com.sample.demo.entity.Patient;
import com.sample.demo.repository.ConditionAtAdmissionRepository;
import com.sample.demo.repository.ConditionAtDischargeRepository;
import com.sample.demo.repository.IndoorAdmissionRepository;
import com.sample.demo.repository.OperationNoteRepository;
import com.sample.demo.repository.PatientRepository;
import com.sample.demo.repository.TreatmentGivenRepository;
import com.sample.demo.repository.InvestigationDoneRepository;
import com.sample.demo.repository.TreatmentAtDischargeRepository;
import java.time.LocalDate;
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

@Service
public class IndoorAdmissionService {


    /**
     * Returns the count of currently admitted (IPD) patients.
     * Only admissions where dateOfDischarge is null and deleted is false.
     */
    public long countCurrentlyAdmitted() {
        return indoorAdmissionRepository.findAll().stream()
            .filter(adm -> adm.getDateOfDischarge() == null && !adm.isDeleted())
            .count();
    }

    @Autowired
    private IndoorAdmissionRepository indoorAdmissionRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private ConditionAtAdmissionRepository conditionAtAdmissionRepository;

    @Autowired
    private ConditionAtDischargeRepository conditionAtDischargeRepository;

    @Autowired
    private InvestigationDoneRepository investigationDoneRepository;

    @Autowired
    private TreatmentAtDischargeRepository treatmentAtDischargeRepository;

    @Autowired
    private TreatmentGivenRepository treatmentGivenRepository;

    @Autowired
    private OperationNoteRepository operationNoteRepository;

    public PagedResponse<IndoorAdmissionListDto> findAll(String search, Pageable pageable) {
        Pageable sorted = applyDefaultSort(pageable);
        Page<IndoorAdmission> page;
        if (search != null && !search.isBlank()) {
            page = indoorAdmissionRepository.findByPatient_NameContainingIgnoreCase(search.trim(), sorted);
        } else {
            page = indoorAdmissionRepository.findAll(sorted);
        }

        return PagedResponse.fromPage(page.map(this::toListDto));
    }

    public IndoorAdmissionDto getById(Long id) {
        IndoorAdmission admission = indoorAdmissionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Indoor admission not found: " + id));
        return toDetailDto(admission);
    }

    public IndoorAdmission getEntity(Long id) {
        return indoorAdmissionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Indoor admission not found: " + id));
    }

    public IndoorAdmissionDto create(IndoorAdmissionCreateRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + request.getPatientId()));

        IndoorAdmission admission = new IndoorAdmission();
        admission.setPatient(patient);
        applyBaseFields(admission, request);
        IndoorAdmission saved = indoorAdmissionRepository.save(admission);
        return toDetailDto(saved);
    }

    public IndoorAdmissionDto update(Long id, IndoorAdmissionCreateRequest request) {
        IndoorAdmission admission = indoorAdmissionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Indoor admission not found: " + id));

        if (!admission.getPatient().getId().equals(request.getPatientId())) {
            Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + request.getPatientId()));
            admission.setPatient(patient);
        }

        applyBaseFields(admission, request);
        IndoorAdmission saved = indoorAdmissionRepository.save(admission);
        return toDetailDto(saved);
    }

    @Transactional
    public IndoorAdmissionDto updateDetails(Long id, IndoorAdmissionDetailsRequest request) {
        IndoorAdmission admission = indoorAdmissionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Indoor admission not found: " + id));

        // Update admission/discharge dates if provided
        if (request.getDateOfAdmission() != null) {
            admission.setDateOfAdmission(request.getDateOfAdmission());
        }
        if (request.getDateOfDischarge() != null) {
            admission.setDateOfDischarge(request.getDateOfDischarge());
        }

        admission.setConditionAtAdmissions(loadEntities(request.getConditionAtAdmissionIds(), conditionAtAdmissionRepository));
        admission.setConditionAtDischarges(loadEntities(request.getConditionAtDischargeIds(), conditionAtDischargeRepository));
        admission.setTreatmentGivens(loadEntities(request.getTreatmentGivenIds(), treatmentGivenRepository));
        admission.setOperationNotes(loadEntities(request.getOperationNoteIds(), operationNoteRepository));
    admission.setInvestigationDones(loadEntities(request.getInvestigationDoneIds(), investigationDoneRepository));
    admission.setTreatmentAtDischarges(loadEntities(request.getTreatmentAtDischargeIds(), treatmentAtDischargeRepository));

        IndoorAdmission saved = indoorAdmissionRepository.save(admission);
        return toDetailDto(saved);
    }

    public List<IndoorAdmissionListDto> findSummariesForPatient(Long patientId) {
        return indoorAdmissionRepository.findByPatientId(patientId)
            .stream()
            .sorted((a, b) -> {
                int cmp = safeCompare(b.getDateOfAdmission(), a.getDateOfAdmission());
                if (cmp != 0) {
                    return cmp;
                }
                return Long.compare(b.getId(), a.getId());
            })
            .map(this::toListDto)
            .collect(Collectors.toList());
    }

    public void delete(Long id) {
        indoorAdmissionRepository.deleteById(id);
    }

    private void applyBaseFields(IndoorAdmission admission, IndoorAdmissionCreateRequest request) {
        admission.setDateOfAdmission(request.getDateOfAdmission());
        admission.setTimeOfAdmission(request.getTimeOfAdmission());
        admission.setDateOfDischarge(request.getDateOfDischarge());
        admission.setWard(request.getWard());
        admission.setRoomNumber(request.getRoomNumber());
        admission.setBedNumber(request.getBedNumber());
        admission.setAdmissionType(request.getAdmissionType());
        admission.setDepartment(request.getDepartment());
        admission.setPolicyNumber(request.getPolicyNumber());
        admission.setAdvancePaymentAmount(request.getAdvancePaymentAmount());
        admission.setGuardianName(request.getGuardianName());
        admission.setGuardianContactNumber(request.getGuardianContactNumber());
        admission.setModeOfArrival(request.getModeOfArrival());
    }

    private IndoorAdmissionListDto toListDto(IndoorAdmission entity) {
        return IndoorAdmissionListDto.builder()
            .id(entity.getId())
            .dateOfAdmission(entity.getDateOfAdmission())
            .dateOfDischarge(entity.getDateOfDischarge())
            .ward(entity.getWard())
            .roomNumber(entity.getRoomNumber())
            .admissionType(entity.getAdmissionType())
            .status(resolveStatus(entity))
            .patient(toPatientSummary(entity.getPatient()))
            .build();
    }

    private IndoorAdmissionDto toDetailDto(IndoorAdmission entity) {
        IndoorAdmissionDto dto = new IndoorAdmissionDto();
        dto.setId(entity.getId());
        dto.setDateOfAdmission(entity.getDateOfAdmission());
        dto.setTimeOfAdmission(entity.getTimeOfAdmission());
        dto.setDateOfDischarge(entity.getDateOfDischarge());
        dto.setWard(entity.getWard());
        dto.setRoomNumber(entity.getRoomNumber());
        dto.setBedNumber(entity.getBedNumber());
        dto.setAdmissionType(entity.getAdmissionType());
        dto.setDepartment(entity.getDepartment());
        dto.setPolicyNumber(entity.getPolicyNumber());
        dto.setAdvancePaymentAmount(entity.getAdvancePaymentAmount());
        dto.setGuardianName(entity.getGuardianName());
        dto.setGuardianContactNumber(entity.getGuardianContactNumber());
        dto.setModeOfArrival(entity.getModeOfArrival());
        dto.setPatient(toPatientSummary(entity.getPatient()));
        dto.setConditionAtAdmissions(entity.getConditionAtAdmissions());
        dto.setConditionAtDischarges(entity.getConditionAtDischarges());
        dto.setTreatmentGivens(entity.getTreatmentGivens());
        dto.setOperationNotes(entity.getOperationNotes());
    dto.setInvestigationDones(entity.getInvestigationDones());
    dto.setTreatmentAtDischarges(entity.getTreatmentAtDischarges());
        return dto;
    }

    private PatientSummaryDto toPatientSummary(Patient patient) {
        if (patient == null) {
            return null;
        }
        return PatientSummaryDto.builder()
            .id(patient.getId())
            .name(patient.getName())
            .age(patient.getAge())
            .gender(patient.getGender())
            .phoneNumber(patient.getPhoneNumber())
            .city(patient.getCity())
            .build();
    }

    private Pageable applyDefaultSort(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 10, defaultSort());
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), defaultSort());
    }

    private Sort defaultSort() {
        return Sort.by(Sort.Order.desc("dateOfAdmission"), Sort.Order.desc("id"));
    }

    private <T> Set<T> loadEntities(Set<Long> ids, JpaRepository<T, Long> repository) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        return new LinkedHashSet<>(repository.findAllById(ids));
    }

    private int safeCompare(LocalDate first, LocalDate second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }
        return first.compareTo(second);
    }

    private String resolveStatus(IndoorAdmission entity) {
        if (entity.getDateOfDischarge() != null) {
            return "Discharged";
        }
        return "Admitted";
    }
}