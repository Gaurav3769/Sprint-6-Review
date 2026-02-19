package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class SubmissionDto {
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String submissionType;
}
