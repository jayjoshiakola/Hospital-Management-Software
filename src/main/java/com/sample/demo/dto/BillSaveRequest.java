package com.sample.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class BillSaveRequest {
    private Long patientId;
    private LocalDate date;
    private BigDecimal discount;
    private BigDecimal paidAmount;
    private String status;
    private List<Line> items = new ArrayList<>();

    @Data
    public static class Line {
        private Long id;
        private Long catalogItemId;
        private String description;
        private int quantity;
        private BigDecimal rate;
    }
}
