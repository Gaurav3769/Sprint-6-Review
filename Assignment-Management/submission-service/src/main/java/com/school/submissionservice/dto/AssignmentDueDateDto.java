package com.school.submissionservice.dto;

import lombok.Data;
import java.util.Date;

@Data
public class AssignmentDueDateDto {
    private Long assignmentId;
    private Date dueDate;
}
