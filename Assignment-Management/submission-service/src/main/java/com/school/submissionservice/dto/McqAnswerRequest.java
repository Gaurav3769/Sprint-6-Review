package com.school.submissionservice.dto;

import lombok.Data;

@Data
public class McqAnswerRequest {
    private Long questionId;
    private String selectedOption;
}

