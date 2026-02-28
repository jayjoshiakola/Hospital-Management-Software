package com.sample.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "investigationdones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestigationDone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
