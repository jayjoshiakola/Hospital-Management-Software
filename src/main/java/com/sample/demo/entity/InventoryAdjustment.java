package com.sample.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory_adjustments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryAdjustment {

    public enum AdjustmentType {
        LOSS,
        DAMAGE,
        CONSUMPTION,
        CORRECTION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private InventoryItem item;

    private LocalDate adjustmentDate;

    /** Quantity delta applied to stock. Negative values reduce stock. */
    private int quantityChange;

    @Enumerated(EnumType.STRING)
    private AdjustmentType type;

    @Column(length = 512)
    private String reason;

    @Column(length = 128)
    private String recordedBy;
}
