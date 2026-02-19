package com.school.assignmentservice.dto;

import lombok.Data;

@Data
public class McqQuestionRequest {

    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;
}

