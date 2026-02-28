package com.sample.demo.dto;

    import lombok.Data;

    @Data
    public class EmpanelledServiceProviderDto {
private Long id;
private String name;
private String serviceType;
private String contactPerson;
private String phone;
private String email;
private String agreementDetails;
private boolean isDeleted;
private boolean deleted;
    }