package com.sample.demo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "bill_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    // id used for equality when present; custom equals/hashCode implemented below
    private Long id;

    @ManyToOne
    @JsonBackReference
    private Bill bill;

    @ManyToOne
    private BillingCatalogItem catalogItem;

    private String description;
    private int quantity;
    private BigDecimal rate;
    private BigDecimal amount;

    @Builder.Default
    @Column(name = "isDeleted")
    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BillItem)) return false;
        BillItem other = (BillItem) o;
        if (this.id != null && other.id != null) {
            return this.id.equals(other.id);
        }
        // if either id is null, treat as not equal (distinct transient instances)
        return false;
    }

    @Override
    public int hashCode() {
        if (this.id != null) return this.id.hashCode();
        return System.identityHashCode(this);
    }

}