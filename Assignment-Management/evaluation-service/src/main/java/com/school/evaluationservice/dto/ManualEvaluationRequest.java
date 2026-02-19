package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class ManualEvaluationRequest {

    private Long submissionId;
    private Integer marksObtained;
    private Integer totalMarks;
    private String feedback;
}

