package com.sample.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BillDto {
    private Long id;
    private Long patientId;
    private String patientName;
    private String patientPhone;
    private LocalDate date;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal discount;
    private String status;
    private List<BillLineDto> items;
}