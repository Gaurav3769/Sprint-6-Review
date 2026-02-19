package com.school.academicservice.dto;

import lombok.Data;

@Data
public class AddStudentToBatchRequest {
    private Long batchId;
    private Long studentId;
}

