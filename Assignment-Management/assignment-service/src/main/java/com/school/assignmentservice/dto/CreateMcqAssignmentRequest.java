package com.school.assignmentservice.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CreateMcqAssignmentRequest {

    private String title;
    private String description;
    private Date dueDate;

    private List<AssignmentTargetRequest> targets;
    private List<McqQuestionRequest> questions;
}

