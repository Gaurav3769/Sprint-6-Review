package com.school.submissionservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="mcq_submission_answers")
@Data
public class McqSubmissionAnswerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long submissionId;

    private Long questionId;

    private String selectedOption;  // A/B/C/D
}

