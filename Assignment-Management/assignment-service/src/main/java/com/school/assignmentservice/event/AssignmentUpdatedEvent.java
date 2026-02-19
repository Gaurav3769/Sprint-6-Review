package com.school.assignmentservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentUpdatedEvent {
    private Long assignmentId;
    private List<String> updatedFields;
    private Long updatedBy;
    private LocalDateTime updatedAt;
}
