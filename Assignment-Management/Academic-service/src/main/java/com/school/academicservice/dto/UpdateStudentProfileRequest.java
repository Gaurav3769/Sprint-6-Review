package com.school.academicservice.dto;

import lombok.Data;

@Data
public class UpdateStudentProfileRequest {
    private Long classEntity;
    private Long sectionEntity;
    private Long houseEntity;
}
