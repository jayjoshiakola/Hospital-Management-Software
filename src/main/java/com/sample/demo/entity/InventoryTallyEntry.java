package com.sample.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory_tallies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryTallyEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private InventoryItem item;

    private LocalDate tallyDate;

    private int countedQuantity;

    private int variance;

    @Column(length = 512)
    private String notes;

    @Column(length = 128)
    private String recordedBy;
}
