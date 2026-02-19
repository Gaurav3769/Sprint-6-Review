package com.school.assignmentservice.controller;

import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.service.StudentAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/assignments/student")
@RequiredArgsConstructor
public class StudentAssignmentController {

    private final StudentAssignmentService studentAssignmentService;

    @GetMapping("/my")
    public List<AssignmentEntity> myAssignments(
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return studentAssignmentService.getMyAssignments(studentId);
    }
}
