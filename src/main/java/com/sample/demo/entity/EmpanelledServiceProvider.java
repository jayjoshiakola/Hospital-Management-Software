package com.sample.demo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.*;

@Entity
@Table(name = "empanelled_service_providers")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmpanelledServiceProvider {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String serviceType;
    private String contactPerson;
    private String phone;
    private String email;
    private String agreementDetails;

    private boolean isDeleted = false;

    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

}