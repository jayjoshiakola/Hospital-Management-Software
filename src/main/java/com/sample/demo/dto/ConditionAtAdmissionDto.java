package com.sample.demo.dto;

    import lombok.Data;

    @Data
    public class ConditionAtAdmissionDto {
private Long id;
private String text;
private String details;
private boolean deleted;
    }