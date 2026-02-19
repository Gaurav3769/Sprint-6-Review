package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class StudentMcqAnswerResponse {
    private Long questionId;
    private String selectedOption;
}
