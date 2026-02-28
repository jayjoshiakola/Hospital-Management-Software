package com.sample.demo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "doctors")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Doctor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String specialization;
    private String contact;
    private String email;
    private boolean active;

    @ElementCollection
    private Set<String> availableDays;

    private boolean isDeleted = false;

    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

}