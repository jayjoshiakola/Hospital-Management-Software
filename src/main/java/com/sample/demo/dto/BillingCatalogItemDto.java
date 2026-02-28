package com.sample.demo.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillingCatalogItemDto {
    private Long id;
    private String name;
    private String code;
    private BigDecimal defaultRate;
    private boolean active;
}
