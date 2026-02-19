package com.school.assignmentservice.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CreateAssignmentRequest {
    private String title;
    private String description;
    private String type;  // MCQ / PDF / TEXT
    private Date dueDate;

    private List<AssignmentTargetRequest> targets;
}

