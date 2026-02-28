package com.sample.demo.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sample.demo.dto.BillSummaryDto;
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.dto.PatientAppointmentDto;
import com.sample.demo.dto.PatientDto;
import com.sample.demo.entity.Patient;
import com.sample.demo.entity.PatientAppointment;
import com.sample.demo.entity.Bill;
import com.sample.demo.repository.PatientAppointmentRepository;
import com.sample.demo.repository.PatientRepository;
import com.sample.demo.service.IndoorAdmissionService;
import com.sample.demo.repository.BillRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientRepository repo;

    @Autowired
    private com.sample.demo.service.PatientService patientService;
    
    @Autowired
    private PatientAppointmentRepository appointmentRepo;
    
    @Autowired
    private IndoorAdmissionService indoorAdmissionService;

    @Autowired
    private BillRepository billRepository;

    

    // Return all patients as DTOs
    @GetMapping
    public PagedResponse<PatientDto> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        if (search != null && !search.isBlank()) {
            return searchInternal(search, page, size);
        }

    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    Page<PatientDto> result = repo.findAllByIsDeletedFalse(pageable).map(this::toPatientDTO);
    return PagedResponse.fromPage(result);
    }

    // Return one patient as DTO
    @GetMapping("/{id}")
    public PatientDto getById(@PathVariable Long id) {
        return repo.findById(id).map(this::toPatientDTO).orElse(null);
    }

    @Autowired
    private com.sample.demo.service.PatientAppointmentService appointmentService;

        // Utility to capitalize each word in a name, handling hyphens and apostrophes
        // Examples: "anne-marie" -> "Anne-Marie", "o'brien" -> "O'Brien"
        private String capitalizeWords(String str) {
            if (str == null || str.isBlank()) return str;
            return java.util.Arrays.stream(str.trim().split("\\s+"))
                .map(this::capitalizeCompound)
                .collect(java.util.stream.Collectors.joining(" "));
        }

        // Capitalize a single token but preserve separators like '-' and '\'' and '.'
        private String capitalizeCompound(String token) {
            if (token == null || token.isEmpty()) return token;
            StringBuilder sb = new StringBuilder(token.length());
            boolean capitalizeNext = true;
            for (int i = 0; i < token.length(); i++) {
                char c = token.charAt(i);
                if (capitalizeNext && Character.isLetter(c)) {
                    sb.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    sb.append(Character.toLowerCase(c));
                }
                // After these separators, capitalize the next letter
                if (c == '-' || c == '\'' || c == '.') {
                    capitalizeNext = true;
                }
            }
            return sb.toString();
        }

    @PostMapping
    public Patient create(@RequestBody Patient p) {
        Patient saved = patientService.createPatient(p);
        // Automatically create an appointment for this patient
        com.sample.demo.entity.PatientAppointment appt = new com.sample.demo.entity.PatientAppointment();
        appt.setPatient(saved);
        appt.setCreatedAt(java.time.LocalDateTime.now());
        appointmentService.save(appt);
        return saved;
    }

    

    @PutMapping("/{id}")
    public Patient update(@PathVariable Long id, @RequestBody Patient p) {
    p.setId(id);
    p.setName(capitalizeWords(p.getName()));
    // Recalculate age from DOB if provided
    if (p.getDateOfBirth() != null) {
        p.setAge(calculateAgeFromDob(p.getDateOfBirth()));
    }
    return repo.save(p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.findById(id).map(existing -> {
            try {
                java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
                f.setAccessible(true);
                f.setBoolean(existing, true);
            } catch (Exception ex) {
                try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { /* ignore */ }
            }
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @GetMapping("/search")
    public PagedResponse<PatientDto> search(
            @RequestParam("query") String q,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return searchInternal(q, page, size);
    }

    @GetMapping("/byIds")
    public List<PatientDto> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids).stream().map(this::toPatientDTO).collect(Collectors.toList());
    }
    
    // --- DTO Mapping Methods ---
  
    public PatientDto toPatientDTO(Patient patient) {
        PatientDto dto = new PatientDto();
        dto.setId(patient.getId());
        dto.setIdentifier(patient.getIdentifier());
        dto.setName(patient.getName());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setAddress(patient.getAddress());
        dto.setCity(patient.getCity());
        dto.setPhoneNumber(patient.getPhoneNumber());
        // Prefer stored age; if missing but DOB present, compute age from DOB
        if (patient.getAge() != null && patient.getAge() > 0) {
            dto.setAge(patient.getAge());
        } else if (patient.getDateOfBirth() != null) {
            dto.setAge(calculateAgeFromDob(patient.getDateOfBirth()));
        } else {
            dto.setAge(null);
        }
        dto.setGender(patient.getGender());
        
        // Always load appointments fresh from repository!
        List<PatientAppointment> appts = appointmentRepo.findByPatientId(patient.getId());
        dto.setAppointments(
            appts.stream()
                .map(this::toAppointmentDTO)
                .collect(Collectors.toList())
        );

        dto.setIndoorAdmissions(indoorAdmissionService.findSummariesForPatient(patient.getId()));
        dto.setBills(
            billRepository.findByPatientIdOrderByDateDesc(patient.getId()).stream()
                .map(this::toBillSummaryDto)
                .collect(Collectors.toList())
        );
        
        return dto;
    }

    private Integer calculateAgeFromDob(java.time.LocalDate dob) {
        if (dob == null) return null;
        try {
            java.time.Period p = java.time.Period.between(dob, java.time.LocalDate.now());
            return p.getYears();
        } catch (Exception ex) {
            return null;
        }
    }


    public PatientAppointmentDto toAppointmentDTO(PatientAppointment appt) {
        PatientAppointmentDto dto = new PatientAppointmentDto();
        dto.setId(appt.getId());
        dto.setBloodPressure(appt.getBloodPressure());
        dto.setWeight(appt.getWeight());
        dto.setCreatedAt(appt.getCreatedAt());
        dto.setStatus(appt.isDeleted() ? "Deleted" : "Active");
        // Add more fields as needed
        return dto;
    }

    private BillSummaryDto toBillSummaryDto(Bill bill) {
        return BillSummaryDto.builder()
            .id(bill.getId())
            .date(bill.getDate())
            .totalAmount(bill.getTotalAmount())
            .paidAmount(bill.getPaidAmount())
            .status(bill.getStatus())
            .build();
    }

    private PagedResponse<PatientDto> searchInternal(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<PatientDto> result = repo
            .findByNameContainingIgnoreCaseAndIsDeletedFalseOrPhoneNumberContainingIgnoreCaseAndIsDeletedFalseOrCityContainingIgnoreCaseAndIsDeletedFalse(query, query, query, pageable)
            .map(this::toPatientDTO);
        return PagedResponse.fromPage(result);
    }
}
