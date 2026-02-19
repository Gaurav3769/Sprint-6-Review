package com.school.academicservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "batch_students")
@Data
public class BatchStudentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private BatchEntity batchEntity;
}

