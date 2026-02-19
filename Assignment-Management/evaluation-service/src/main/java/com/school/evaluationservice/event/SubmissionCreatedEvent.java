package com.school.evaluationservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionCreatedEvent {
    private Long submissionId;
    private Long assignmentId;
    private Long studentId;
    private String submissionType;
    private LocalDateTime submittedAt;
    private String status;
}
