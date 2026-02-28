package com.sample.demo.dto;

    import lombok.Data;

    @Data
    public class InventoryItemDto {
private Long id;
private String name;
private String category;
private String unit;
private int stock;
private int reorderLevel;
private boolean isDeleted;
private boolean deleted;
    }