package com.sample.demo.dto;

    import java.util.Set;

import lombok.Data;

    @Data
    public class RoomDto {
private Long id;
private String ward;
private String roomNumber;
private String type;
//private Set<Bed> beds;
private boolean isDeleted;
private boolean isAvailable;
private boolean deleted;
    }