package com.sample.demo.entity;

import java.time.LocalDate;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"appointments", "indoorAdmissions"})
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String name;
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private String phoneNumber;
    private Integer age;
    private String gender;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<PatientAppointment> appointments;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<IndoorAdmission> indoorAdmissions;

    @Builder.Default
    @Column(name = "isDeleted")
    private boolean isDeleted = false;
    @Builder.Default
    private boolean deleted = false;
    // Unique random identifier for external/reference use (UUID string)
    @jakarta.persistence.Column(name = "identifier", unique = true, nullable = false)
    @lombok.Builder.Default
    private String identifier = "";
    public void setId(Long id) {
        this.id = id;
    }

    // Override Lombok-generated setter to ensure names are stored consistently capitalized.
    public void setName(String name) {
        this.name = com.sample.demo.util.NameUtils.capitalizeWords(name);
    }

    @jakarta.persistence.PrePersist
    public void ensureIdentifier() {
        if (this.identifier == null || this.identifier.isBlank()) {
            this.identifier = java.util.UUID.randomUUID().toString();
        }
    }

}