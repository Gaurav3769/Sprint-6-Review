package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class McqAnswerResponse {
    private Long questionId;
    private String correctOption;
}
