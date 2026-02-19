package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class AutoMcqEvaluationRequest {

    private Long submissionId;
    private Integer totalMarks;
}
