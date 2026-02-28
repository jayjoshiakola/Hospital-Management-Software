package com.sample.demo.dto;

    import lombok.Data;

    @Data
    public class ChiefComplaintDto {
private Long id;
private String text;
private String details;
private boolean deleted;
    }