package com.sample.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "treatmentatdischarges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentAtDischarge {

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
    public void setId(Long id) { this.id = id; }

}
