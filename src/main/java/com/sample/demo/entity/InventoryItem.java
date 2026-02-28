package com.sample.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(name = "inventory_items_new")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String unit;
    private int stock;
    private int reorderLevel;
    private String location;
    @Column(length = 1024)
    private String description;
    private LocalDate lastTallyDate;

    @Builder.Default
    private boolean isDeleted = false;

    @Builder.Default
    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

    public boolean isActive() {
        return !deleted && !isDeleted;
    }

    public void adjustStock(int delta) {
        this.stock = Math.max(0, this.stock + delta);
    }

    public void applyTally(int countedQuantity, LocalDate tallyDate) {
        this.stock = Math.max(0, countedQuantity);
        this.lastTallyDate = tallyDate;
    }
}