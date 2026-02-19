package com.school.evaluationservice.service;

import com.school.evaluationservice.client.AssignmentResilienceClient;
import com.school.evaluationservice.client.SubmissionAnswerResilienceClient;
import com.school.evaluationservice.client.SubmissionResilienceClient;
import com.school.evaluationservice.dto.*;
import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.exception.BadRequestException;
import com.school.evaluationservice.exception.ResourceNotFoundException;
import com.school.evaluationservice.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;

    private final SubmissionResilienceClient submissionResilienceClient;
    private final AssignmentResilienceClient assignmentResilienceClient;
    private final SubmissionAnswerResilienceClient submissionAnswerResilienceClient;

    public EvaluationEntity manualEvaluate(ManualEvaluationRequest request, Long teacherId) {

        SubmissionDto submission =
                submissionResilienceClient.getSubmission(request.getSubmissionId()).join();

        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found");
        }

        EvaluationEntity evaluation = evaluationRepository.findBySubmissionId(request.getSubmissionId())
                .orElse(new EvaluationEntity());

        evaluation.setSubmissionId(submission.getId());
        evaluation.setAssignmentId(submission.getAssignmentId());
        evaluation.setStudentId(submission.getStudentId());
        evaluation.setTeacherId(teacherId);

        evaluation.setMarksObtained(request.getMarksObtained());
        evaluation.setTotalMarks(request.getTotalMarks());
        evaluation.setFeedback(request.getFeedback());
        evaluation.setStatus("EVALUATED");
        evaluation.setEvaluatedAt(new Date());

        return evaluationRepository.save(evaluation);
    }

    public EvaluationEntity autoEvaluateFromSubmissionEvent(Long submissionId) {

        SubmissionDto submission =
                submissionResilienceClient.getSubmission(submissionId).join();

        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found OR submission-service down");
        }

        if (!"MCQ".equalsIgnoreCase(submission.getSubmissionType())) {
            throw new BadRequestException("This submission is not MCQ type");
        }

        List<McqQuestionDto> questions =
                assignmentResilienceClient.getMcqQuestions(submission.getAssignmentId()).join();

        List<McqAnswerDto> answers =
                submissionAnswerResilienceClient.getMcqAnswers(submission.getId()).join();

        if (questions == null || questions.isEmpty()) {
            throw new ResourceNotFoundException("No MCQ questions found OR assignment-service down");
        }

        if (answers == null || answers.isEmpty()) {
            throw new ResourceNotFoundException("No MCQ answers found OR submission-service down");
        }

        AssignmentDto assignment =
                assignmentResilienceClient.getAssignment(submission.getAssignmentId()).join();

        if (assignment == null) {
            throw new ResourceNotFoundException("Assignment not found OR assignment-service down");
        }

        Long teacherId = assignment.getTeacherId();

        Map<Long, String> correctMap = new HashMap<>();
        for (McqQuestionDto q : questions) {
            correctMap.put(q.getId(), q.getCorrectOption());
        }

        int score = 0;
        for (McqAnswerDto a : answers) {
            String correct = correctMap.get(a.getQuestionId());
            if (correct != null && a.getSelectedOption() != null &&
                    correct.trim().equalsIgnoreCase(a.getSelectedOption().trim())) {
                score++;
            }
        }

        int totalMarks = questions.size();

        EvaluationEntity evaluation = evaluationRepository.findBySubmissionId(submission.getId())
                .orElse(new EvaluationEntity());

        evaluation.setSubmissionId(submission.getId());
        evaluation.setAssignmentId(submission.getAssignmentId());
        evaluation.setStudentId(submission.getStudentId());

        evaluation.setTeacherId(teacherId);

        evaluation.setMarksObtained(score);
        evaluation.setTotalMarks(totalMarks);
        evaluation.setFeedback("Auto Evaluated MCQ");
        evaluation.setStatus("EVALUATED");
        evaluation.setEvaluatedAt(new Date());

        return evaluationRepository.save(evaluation);
    }

    public EvaluationEntity autoEvaluateMcq(AutoMcqEvaluationRequest request) {
        return autoEvaluateFromSubmissionEvent(request.getSubmissionId());
    }

    public EvaluationEntity updateEvaluation(Long evaluationId, Long teacherId, UpdateEvaluationRequest request) {

        EvaluationEntity evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation not found"));

        if (evaluation.getTeacherId() == null || !evaluation.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("You cannot update someone else's evaluation");
        }

        evaluation.setMarksObtained(request.getMarksObtained());
        evaluation.setTotalMarks(request.getTotalMarks());
        evaluation.setFeedback(request.getFeedback());

        return evaluationRepository.save(evaluation);
    }

    public void deleteEvaluation(Long evaluationId, Long teacherId) {

        EvaluationEntity evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation not found"));

        if (evaluation.getTeacherId() == null || !evaluation.getTeacherId().equals(teacherId)) {
            throw new BadRequestException("You cannot delete someone else's evaluation");
        }

        evaluationRepository.delete(evaluation);
    }
}
