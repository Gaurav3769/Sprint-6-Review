package com.school.submissionservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationCompletedEvent {

    private Long evaluationId;
    private Long assignmentId;
    private Long submissionId;
    private Long studentId;
    private Long teacherId;

    private Integer marksObtained;
    private Integer totalMarks;

    private String feedback;
    private String status;

    private Date evaluatedAt;
}
