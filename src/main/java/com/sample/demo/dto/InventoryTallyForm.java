package com.sample.demo.dto;

import lombok.Data;

@Data
public class InventoryTallyForm {
    private Long itemId;
    private int countedQuantity;
    private String notes;
    private String recordedBy;
}
