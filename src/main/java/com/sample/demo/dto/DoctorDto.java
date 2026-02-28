package com.sample.demo.dto;

    import java.util.Set;

import lombok.Data;

    @Data
    public class DoctorDto {
private Long id;
private String name;
private String specialization;
private String contact;
private String email;
private boolean active;
private Set<String> availableDays;
private boolean isDeleted;
private boolean deleted;
    }