package com.school.academicservice.entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "student_academic")
@Data
public class StudentAcademicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassEntity classEntity;

    @ManyToOne
    @JoinColumn(name = "section_id")
    private SectionEntity sectionEntity;

    @ManyToOne
    @JoinColumn(name = "house_id")
    private HouseEntity houseEntity;
}

