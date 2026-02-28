package com.sample.demo.dto;

    import lombok.Data;

    @Data
    public class PreviousMedicalHistoryDto {
private Long id;
private String text;
private String details;
private boolean deleted;
    }