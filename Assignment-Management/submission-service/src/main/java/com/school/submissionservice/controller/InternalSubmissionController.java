package com.school.submissionservice.controller;

import com.school.submissionservice.entity.McqSubmissionAnswerEntity;
import com.school.submissionservice.repository.McqSubmissionAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/submissions/internal")
@RequiredArgsConstructor
public class InternalSubmissionController {

    private final McqSubmissionAnswerRepository mcqSubmissionAnswerRepository;

    @GetMapping("/{submissionId}/mcq-answers")
    public List<McqSubmissionAnswerEntity> getMcqAnswers(@PathVariable Long submissionId) {
        return mcqSubmissionAnswerRepository.findBySubmissionId(submissionId);
    }
}
