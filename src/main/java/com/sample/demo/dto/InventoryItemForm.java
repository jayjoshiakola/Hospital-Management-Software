package com.sample.demo.dto;

import lombok.Data;

@Data
public class InventoryItemForm {
    private Long id;

    private String name;

    private String category;

    private String unit;

    private String location;

    private String description;

    private int stock = 0;

    private int reorderLevel = 0;
}
