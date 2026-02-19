package com.school.academicservice.dto;

import lombok.Data;

@Data
public class CreateSectionRequest {
    private String name;
    private Long classId;
}

