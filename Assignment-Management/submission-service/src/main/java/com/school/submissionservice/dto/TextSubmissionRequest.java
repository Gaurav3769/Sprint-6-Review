package com.school.submissionservice.dto;

import lombok.Data;

@Data
public class TextSubmissionRequest {
    private Long assignmentId;
    private String textAnswer;
}

