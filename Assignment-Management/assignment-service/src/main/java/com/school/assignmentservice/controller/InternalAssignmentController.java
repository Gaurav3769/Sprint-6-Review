package com.school.assignmentservice.controller;

import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.entity.McqQuestionEntity;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.McqQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments/internal")
@RequiredArgsConstructor
public class InternalAssignmentController {

    private final McqQuestionRepository mcqQuestionRepository;
    private  final AssignmentRepository assignmentRepository;
    @GetMapping("/{assignmentId}/mcqs")
    public List<McqQuestionEntity> getMcqs(@PathVariable Long assignmentId) {
        return mcqQuestionRepository.findByAssignmentId(assignmentId);
    }

    @GetMapping("/{assignmentId}")
    public AssignmentEntity getAssignmentInternal(@PathVariable Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
    }
}
