package com.school.submissionservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class AssignmentSnapshot {

    @Id
    private Long assignmentId;

    private Long courseId;
    private String title;
    private String type;
    private LocalDateTime dueDate;
    private Long createdBy;
    private LocalDateTime createdAt;
}
