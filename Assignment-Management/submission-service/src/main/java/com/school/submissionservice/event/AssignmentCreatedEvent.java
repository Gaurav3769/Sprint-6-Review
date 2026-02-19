package com.school.submissionservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentCreatedEvent {
    private Long assignmentId;
    private Long courseId;
    private String title;
    private String type;
    private LocalDateTime dueDate;
    private Long createdBy;
    private LocalDateTime createdAt;
}
