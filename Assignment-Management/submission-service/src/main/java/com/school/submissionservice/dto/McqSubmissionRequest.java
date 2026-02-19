package com.school.submissionservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class McqSubmissionRequest {
    private Long assignmentId;
    private List<McqAnswerRequest> answers;
}

