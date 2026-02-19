package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class UpdateEvaluationRequest {
    private int marksObtained;
    private int totalMarks;
    private String feedback;
}
