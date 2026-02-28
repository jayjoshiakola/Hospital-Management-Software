package com.sample.demo.dto;

import com.sample.demo.entity.InventoryAdjustment;
import lombok.Data;

@Data
public class InventoryAdjustmentForm {
    private Long itemId;
    private InventoryAdjustment.AdjustmentType type = InventoryAdjustment.AdjustmentType.LOSS;
    private int quantity = 0;
    private String reason;
    private String recordedBy;
}
