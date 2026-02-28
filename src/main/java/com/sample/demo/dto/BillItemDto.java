package com.sample.demo.dto;

    import java.math.BigDecimal;

import com.sample.demo.entity.Bill;

import lombok.Data;

    @Data
    public class BillItemDto {
private Long id;
private Bill bill;
private String description;
private int quantity;
private BigDecimal rate;
private BigDecimal amount;
private boolean isDeleted;
private boolean deleted;
    }