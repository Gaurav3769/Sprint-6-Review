package com.school.submissionservice.controller;


import com.school.submissionservice.dto.TeacherSubmissionSummaryDto;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.repository.SubmissionRepository;
import com.school.submissionservice.service.SubmissionService;
import com.school.submissionservice.service.TeacherDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/submissions/teacher")
@RequiredArgsConstructor
public class TeacherSubmissionController {

    private final SubmissionRepository submissionRepository;
    private final TeacherDashboardService teacherDashboardService;
    private final SubmissionService submissionService;
    @GetMapping("/my")
    public List<SubmissionEntity> getMyAllSubmissions(
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return submissionService.getAllSubmissionsOfTeacher(teacherId);
    }
    @GetMapping("/assignment/{assignmentId}")
    public List<SubmissionEntity> getSubmissionsByAssignment(
            @PathVariable Long assignmentId
    ) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    @GetMapping("/{submissionId}")
    public SubmissionEntity getSubmissionById(
            @PathVariable Long submissionId
    ) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
    }

    @GetMapping("/dashboard/summary")
    public TeacherSubmissionSummaryDto getTeacherDashboardSummary(
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return teacherDashboardService.getTeacherSummary(teacherId);
    }

    @GetMapping("/my/filter")
    public List<SubmissionEntity> filterMySubmissions(
            @RequestHeader("X-User-Id") Long teacherId,
            @RequestParam String status
    ) {
        return submissionService.getAllSubmissionsOfTeacherByStatus(teacherId, status);
    }
}

