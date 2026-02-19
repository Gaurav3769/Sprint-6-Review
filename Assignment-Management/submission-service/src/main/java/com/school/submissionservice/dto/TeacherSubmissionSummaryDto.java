package com.school.submissionservice.dto;

import lombok.Data;
import java.util.Map;

@Data
public class TeacherSubmissionSummaryDto {

    private Long teacherId;

    private long totalSubmissions;
    private long totalSubmitted;
    private long totalLate;

    private Map<Long, Long> assignmentWiseSubmissionCount;
}
