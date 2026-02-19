package com.school.assignmentservice.controller;

import com.school.assignmentservice.dto.*;
import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.entity.McqQuestionEntity;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.McqQuestionRepository;
import com.school.assignmentservice.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/assignments/teacher")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentRepository assignmentRepository;
private final McqQuestionRepository mcqQuestionRepository;
    @PostMapping("/create")
    public AssignmentEntity createAssignment(
            @RequestBody CreateAssignmentRequest request,
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return assignmentService.createAssignment(request, teacherId);
    }

    @PostMapping(value = "/create/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AssignmentEntity createPdfAssignment(
            @RequestPart("data") String data,
            @RequestPart("file") MultipartFile file,
            @RequestHeader("X-User-Id") Long teacherId
    ) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        CreateAssignmentRequest request = mapper.readValue(data, CreateAssignmentRequest.class);

        return assignmentService.createPdfAssignment(request, file, teacherId);
    }
    @PostMapping("/create/mcq")
    public AssignmentEntity createMcqAssignment(
            @RequestBody CreateMcqAssignmentRequest request,
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return assignmentService.createMcqAssignment(request, teacherId);
    }
    @GetMapping("/my-ids")
    public List<Long> getMyAssignmentIds(@RequestHeader("X-User-Id") Long teacherId) {
        return assignmentRepository.findIdsByTeacherId(teacherId);
    }

    @GetMapping("/my")
    public List<AssignmentEntity> getMyAssignments(@RequestHeader("X-User-Id") Long teacherId , Sort sort ) {
        return assignmentRepository.findByTeacherId(teacherId , Sort.by(Sort.Direction.DESC,"createdAt"));
    }


    @GetMapping("/{assignmentId}/due-date")
    public Date getDueDate(@PathVariable Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"))
                .getDueDate();
    }
    @PutMapping("/{assignmentId}")
    public AssignmentEntity updateAssignment(@PathVariable Long assignmentId,
                                             @RequestHeader("X-User-Id") Long teacherId,
                                             @RequestBody UpdateAssignmentRequest request) {
        return assignmentService.updateAssignment(assignmentId, teacherId, request);
    }


    @PutMapping(value = "/update/pdf/{assignmentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AssignmentEntity updatePdfAssignment(
            @PathVariable Long assignmentId,
            @RequestHeader("X-User-Id") Long teacherId,
            @RequestPart("data") String data,
            @RequestPart("file") MultipartFile file
    ) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        CreateAssignmentRequest request = mapper.readValue(data, CreateAssignmentRequest.class);

        return assignmentService.updatePdfAssignment(request, file, teacherId, assignmentId);
    }


    @PutMapping("/{assignmentId}/targets")
    public String updateTargets(@PathVariable Long assignmentId,
                                @RequestHeader("X-User-Id") Long teacherId,
                                @RequestBody UpdateAssignmentTargetsRequest request) {
        assignmentService.updateTargets(assignmentId, teacherId, request);
        return "Targets updated successfully";
    }
    @DeleteMapping("/{assignmentId}")
    public String deleteAssignment(@PathVariable Long assignmentId,
                                   @RequestHeader("X-User-Id") Long teacherId) {
        assignmentService.deleteAssignment(assignmentId, teacherId);
        return "Assignment deleted successfully";
    }
    @PutMapping("/mcq/{questionId}")
    public McqQuestionEntity updateMcq(@PathVariable Long questionId,
                                       @RequestBody UpdateMcqRequest request) {
        return assignmentService.updateMcq(questionId, request);
    }

    @DeleteMapping("/mcq/{questionId}")
    public String deleteMcq(@PathVariable Long questionId) {
        assignmentService.deleteMcq(questionId);
        return "MCQ deleted successfully";
    }
    @GetMapping("/assignments/{assignmentId}/mcq-answers")
    public List<McqAnswerResponse> getMcqAnswers(@PathVariable Long assignmentId) {
        return assignmentService.getMcqAnswers(assignmentId);
    }

    @GetMapping("/{assignmentId}")
    public AssignmentEntity getAssignmentById(@PathVariable Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
    }



}

