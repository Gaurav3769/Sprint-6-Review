package com.school.assignmentservice.dto;

import lombok.Data;
import java.util.Date;

@Data
public class UpdateAssignmentRequest {
    private String title;
    private String description;
    private String type;
    private Date dueDate;
}
