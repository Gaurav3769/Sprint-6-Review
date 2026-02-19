package com.school.submissionservice.dto;

import lombok.Data;

@Data
public class StudentMcqAnswerResponse {
    private Long questionId;
    private String selectedOption;
}
