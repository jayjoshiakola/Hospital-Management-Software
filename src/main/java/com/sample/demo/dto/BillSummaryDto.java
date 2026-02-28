package com.sample.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillSummaryDto {
    private Long id;
    private LocalDate date;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private String status;
}
