package com.school.evaluationservice.controller;

import com.school.evaluationservice.dto.AutoMcqEvaluationRequest;
import com.school.evaluationservice.dto.ManualEvaluationRequest;
import com.school.evaluationservice.dto.UpdateEvaluationRequest;
import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.repository.EvaluationRepository;
import com.school.evaluationservice.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final EvaluationRepository evaluationRepository;

    @PostMapping("/teacher/manual")
    public EvaluationEntity manualEvaluate(
            @RequestBody ManualEvaluationRequest request,
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return evaluationService.manualEvaluate(request, teacherId);
    }

    @PostMapping("/teacher/mcq/auto")
    public EvaluationEntity autoEvaluateMcq(
            @RequestBody AutoMcqEvaluationRequest request,
            @RequestHeader("X-User-Id") Long teacherId
    ) {
        return evaluationService.autoEvaluateMcq(request);
    }

    @GetMapping("/student/my")
    public List<EvaluationEntity> myEvaluations(
            @RequestHeader("X-User-Id") Long studentId
    ) {
        return evaluationRepository.findByStudentId(studentId);
    }

    @PutMapping("/teacher/{evaluationId}")
    public EvaluationEntity updateEvaluation(@PathVariable Long evaluationId,
                                             @RequestHeader("X-User-Id") Long teacherId,
                                             @RequestBody UpdateEvaluationRequest request) {
        return evaluationService.updateEvaluation(evaluationId, teacherId, request);
    }
    @DeleteMapping("/teacher/{evaluationId}")
    public String deleteEvaluation(@PathVariable Long evaluationId,
                                   @RequestHeader("X-User-Id") Long teacherId) {
        evaluationService.deleteEvaluation(evaluationId, teacherId);
        return "Evaluation deleted successfully";
    }

    @GetMapping("/teacher/submission/{submissionId}")
    public EvaluationEntity getEvaluationBySubmission(@PathVariable Long submissionId) {

        System.out.println("SUBMISSION ID RECEIVED = " + submissionId);

        return evaluationRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));
    }

}
