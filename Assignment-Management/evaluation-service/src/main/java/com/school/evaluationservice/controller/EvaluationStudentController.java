package com.school.evaluationservice.controller;

import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluations/student")
@RequiredArgsConstructor
public class EvaluationStudentController {

    private final EvaluationRepository evaluationRepository;

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<?> getEvaluationBySubmissionId(@PathVariable Long submissionId) {

        return evaluationRepository.findBySubmissionId(submissionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());   // ✅ return 404
    }

    @GetMapping("/test")
    public String test() {
        return "Student Controller Working";
    }
}
