package com.school.academicservice.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Table(name = "batches")
@Data
public class BatchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
}
