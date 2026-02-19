package com.school.submissionservice.controller;

import com.school.submissionservice.dto.McqSubmissionRequest;
import com.school.submissionservice.dto.StudentMcqAnswerResponse;
import com.school.submissionservice.dto.TextSubmissionRequest;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.repository.SubmissionRepository;
import com.school.submissionservice.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/submissions/student")
@RequiredArgsConstructor
public class StudentSubmissionController {

    private final SubmissionService submissionService;

    private final SubmissionRepository submissionRepository;

    @PostMapping("/submit/text")
    public SubmissionEntity submitText(
            @RequestBody TextSubmissionRequest request,
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return submissionService.submitText(request, studentId);
    }

    @PostMapping("/submit/mcq")
    public SubmissionEntity submitMcq(
            @RequestBody McqSubmissionRequest request,
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return submissionService.submitMcq(request, studentId);
    }

    @PostMapping(value="/submit/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SubmissionEntity submitFile(
            @RequestParam("assignmentId") Long assignmentId,
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return submissionService.submitFile(assignmentId, file, studentId);
    }
    @GetMapping("/my")
    public List<SubmissionEntity> mySubmissions(
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return submissionRepository.findByStudentId(studentId , Sort.by(Sort.Direction.DESC,"submittedAt"));
    }

    @GetMapping("/assignment/{assignmentId}")
    public SubmissionEntity mySubmissionForAssignment(
            @PathVariable Long assignmentId,
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId)
                .orElseThrow(() -> new RuntimeException("No submission found"));
    }
    @GetMapping("/submissions/{submissionId}/mcq-answers")
    public List<StudentMcqAnswerResponse> getStudentAnswers(@PathVariable Long submissionId) {
        return submissionService.getStudentMcqAnswers(submissionId);
    }


    @GetMapping("/teacher/student/{studentId}")
    public ResponseEntity<List<SubmissionEntity>> getSubmissionsOfStudent(
            @RequestHeader("X-User-Id") Long teacherId,
            @PathVariable Long studentId
    ) {
        return ResponseEntity.ok(submissionService.getSubmissionsOfStudent(teacherId, studentId));
    }

}

