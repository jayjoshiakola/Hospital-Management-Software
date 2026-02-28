package com.sample.demo.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BillingCatalogItemRequest {
    private Long id;
    private String name;
    private String code;
    private BigDecimal defaultRate;
}
