package com.school.evaluationservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "evaluations")
@Data
public class EvaluationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long assignmentId;
    private Long submissionId;
    private Long studentId;
    private Long teacherId;

    private Integer marksObtained;
    private Integer totalMarks;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private String status;  // PENDING / EVALUATED

    private Date evaluatedAt = new Date();
}
