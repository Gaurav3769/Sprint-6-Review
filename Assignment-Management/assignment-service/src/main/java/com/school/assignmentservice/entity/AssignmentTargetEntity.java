package com.school.assignmentservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "assignment_targets")
@Data
public class AssignmentTargetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long assignmentId;

    private String targetType;

    private Long targetId;

}
