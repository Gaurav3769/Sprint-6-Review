package com.school.academicservice.entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "houses")
@Data
public class HouseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
}

