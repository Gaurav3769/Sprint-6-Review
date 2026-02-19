package com.school.assignmentservice.dto;

import lombok.Data;

@Data
public class AssignmentTargetRequest {
    private String targetType; // CLASS/SECTION/HOUSE/BATCH/STUDENT/ALL
    private Long targetId;
}

