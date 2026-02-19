package com.school.academicservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PendingStudentResponse {
    private Long id;
    private String name;
    private String email;
}
