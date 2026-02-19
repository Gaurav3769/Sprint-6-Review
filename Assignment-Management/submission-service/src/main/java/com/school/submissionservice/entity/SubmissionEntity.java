package com.school.submissionservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name="submissions")
@Data
public class SubmissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long assignmentId;

    private Long studentId;

    private String submissionType;
    // TEXT / FILE / MCQ

    @Column(columnDefinition = "TEXT")
    private String textAnswer;

    private String fileName;
    private String fileUrl;
    private Integer marksObtained;

    private String status;
    // SUBMITTED / LATE / NOT_SUBMITTED
    private Date evaluatedAt;

    private Double marks;
    private Double totalMarks;
    private String feedback;
    private Date submittedAt = new Date();
}
