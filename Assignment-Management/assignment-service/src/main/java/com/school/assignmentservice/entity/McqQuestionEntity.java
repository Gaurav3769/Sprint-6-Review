package com.school.assignmentservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "mcq_questions")
@Data
public class McqQuestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long assignmentId;

    private String question;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    private String correctOption;
}

