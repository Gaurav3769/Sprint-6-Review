package com.school.academicservice.controller;

import com.school.academicservice.dto.PendingStudentResponse;
import com.school.academicservice.service.AcademicAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/academic/admin")
@RequiredArgsConstructor
public class AcademicAdminController {

    private final AcademicAdminService academicAdminService;

    @GetMapping("/pending-students")
    public List<PendingStudentResponse> getPendingStudents() {
        return academicAdminService.getPendingStudents();
    }
}
