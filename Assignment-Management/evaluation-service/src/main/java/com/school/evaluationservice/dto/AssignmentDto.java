package com.school.evaluationservice.dto;

import lombok.Data;

import java.util.Date;

@Data
public class AssignmentDto {
    private Long id;
    private String title;
    private String description;
    private Long teacherId;
    private String type;
    private Date dueDate;


}
