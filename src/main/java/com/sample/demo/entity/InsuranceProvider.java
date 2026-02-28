package com.sample.demo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.*;

@Entity
@Table(name = "insuranceproviders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsuranceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String text;

    @Column(length = 2048)
    private String details;
    @Builder.Default
    @jakarta.persistence.Column(name = "isDeleted")
    private boolean isDeleted = false;

    @Builder.Default
    private boolean deleted = false;
    public boolean getIsDeleted() { return this.isDeleted; }
    public void setIsDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }
    public void setId(Long id) {
        this.id = id;
    }

}