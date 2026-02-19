package com.school.evaluationservice.dto;

import lombok.Data;

@Data
public class McqAnswerDto {
    private Long questionId;
    private String selectedOption;
}

