package com.sample.demo.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillLineDto {
    private Long id;
    private Long catalogItemId;
    private String catalogItemName;
    private String description;
    private int quantity;
    private BigDecimal rate;
    private BigDecimal amount;
}
