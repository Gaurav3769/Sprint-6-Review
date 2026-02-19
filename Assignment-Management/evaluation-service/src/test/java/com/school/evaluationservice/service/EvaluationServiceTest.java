package com.school.evaluationservice.service;

import com.school.evaluationservice.client.AssignmentResilienceClient;
import com.school.evaluationservice.client.SubmissionAnswerResilienceClient;
import com.school.evaluationservice.client.SubmissionResilienceClient;
import com.school.evaluationservice.dto.*;
import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.repository.EvaluationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvaluationServiceTest {

    @Mock
    private EvaluationRepository evaluationRepository;

    @Mock
    private SubmissionResilienceClient submissionResilienceClient;

    @Mock
    private AssignmentResilienceClient assignmentResilienceClient;

    @Mock
    private SubmissionAnswerResilienceClient submissionAnswerResilienceClient;

    @InjectMocks
    private EvaluationService evaluationService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- MANUAL EVALUATION ----------------

    @Test
    void manualEvaluate_shouldEvaluateSuccessfully() {

        ManualEvaluationRequest request = new ManualEvaluationRequest();
        request.setSubmissionId(1L);
        request.setMarksObtained(8);
        request.setTotalMarks(10);
        request.setFeedback("Good");

        SubmissionDto submission = new SubmissionDto();
        submission.setId(1L);
        submission.setAssignmentId(100L);
        submission.setStudentId(200L);

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(submission));

        when(evaluationRepository.findBySubmissionId(1L))
                .thenReturn(Optional.empty());

        EvaluationEntity saved = new EvaluationEntity();
        saved.setId(10L);
        saved.setSubmissionId(1L);

        when(evaluationRepository.save(any(EvaluationEntity.class)))
                .thenReturn(saved);

        EvaluationEntity result = evaluationService.manualEvaluate(request, 500L);

        assertNotNull(result);
        assertEquals(10L, result.getId());

        verify(evaluationRepository, times(1)).save(any(EvaluationEntity.class));
    }

    @Test
    void manualEvaluate_shouldThrowIfSubmissionNotFound() {

        ManualEvaluationRequest request = new ManualEvaluationRequest();
        request.setSubmissionId(1L);

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(null));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.manualEvaluate(request, 500L));

        assertEquals("Submission not found", ex.getMessage());
    }

    // ---------------- AUTO MCQ EVALUATION ----------------

    @Test
    void autoEvaluateFromSubmissionEvent_shouldEvaluateMcqCorrectly() {

        SubmissionDto submission = new SubmissionDto();
        submission.setId(1L);
        submission.setAssignmentId(100L);
        submission.setStudentId(200L);
        submission.setSubmissionType("MCQ");

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(submission));

        McqQuestionDto q1 = new McqQuestionDto();
        q1.setId(11L);
        q1.setCorrectOption("A");

        McqQuestionDto q2 = new McqQuestionDto();
        q2.setId(12L);
        q2.setCorrectOption("B");

        when(assignmentResilienceClient.getMcqQuestions(100L))
                .thenReturn(CompletableFuture.completedFuture(List.of(q1, q2)));

        McqAnswerDto a1 = new McqAnswerDto();
        a1.setQuestionId(11L);
        a1.setSelectedOption("A");

        McqAnswerDto a2 = new McqAnswerDto();
        a2.setQuestionId(12L);
        a2.setSelectedOption("C");

        when(submissionAnswerResilienceClient.getMcqAnswers(1L))
                .thenReturn(CompletableFuture.completedFuture(List.of(a1, a2)));

        AssignmentDto assignment = new AssignmentDto();
        assignment.setId(100L);
        assignment.setTeacherId(999L);

        when(assignmentResilienceClient.getAssignment(100L))
                .thenReturn(CompletableFuture.completedFuture(assignment));

        when(evaluationRepository.findBySubmissionId(1L))
                .thenReturn(Optional.empty());

        EvaluationEntity saved = new EvaluationEntity();
        saved.setId(50L);
        saved.setMarksObtained(1);
        saved.setTotalMarks(2);

        when(evaluationRepository.save(any(EvaluationEntity.class)))
                .thenReturn(saved);

        EvaluationEntity result = evaluationService.autoEvaluateFromSubmissionEvent(1L);

        assertNotNull(result);
        assertEquals(50L, result.getId());

        verify(evaluationRepository, times(1)).save(any(EvaluationEntity.class));
    }

    @Test
    void autoEvaluateFromSubmissionEvent_shouldThrowIfSubmissionNotFound() {

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(null));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.autoEvaluateFromSubmissionEvent(1L));

        assertTrue(ex.getMessage().contains("Submission not found"));
    }

    @Test
    void autoEvaluateFromSubmissionEvent_shouldThrowIfNotMcqSubmission() {

        SubmissionDto submission = new SubmissionDto();
        submission.setId(1L);
        submission.setSubmissionType("TEXT");

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(submission));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.autoEvaluateFromSubmissionEvent(1L));

        assertEquals("This submission is not MCQ type", ex.getMessage());
    }

    @Test
    void autoEvaluateFromSubmissionEvent_shouldThrowIfNoAnswersFound() {

        SubmissionDto submission = new SubmissionDto();
        submission.setId(1L);
        submission.setAssignmentId(100L);
        submission.setStudentId(200L);
        submission.setSubmissionType("MCQ");

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(submission));

        McqQuestionDto q1 = new McqQuestionDto();
        q1.setId(11L);
        q1.setCorrectOption("A");

        when(assignmentResilienceClient.getMcqQuestions(100L))
                .thenReturn(CompletableFuture.completedFuture(List.of(q1)));

        when(submissionAnswerResilienceClient.getMcqAnswers(1L))
                .thenReturn(CompletableFuture.completedFuture(List.of()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.autoEvaluateFromSubmissionEvent(1L));

        assertTrue(ex.getMessage().contains("No MCQ answers found"));
    }

    @Test
    void autoEvaluateFromSubmissionEvent_shouldThrowIfAssignmentNotFound() {

        SubmissionDto submission = new SubmissionDto();
        submission.setId(1L);
        submission.setAssignmentId(100L);
        submission.setStudentId(200L);
        submission.setSubmissionType("MCQ");

        when(submissionResilienceClient.getSubmission(1L))
                .thenReturn(CompletableFuture.completedFuture(submission));

        McqQuestionDto q1 = new McqQuestionDto();
        q1.setId(11L);
        q1.setCorrectOption("A");

        McqAnswerDto a1 = new McqAnswerDto();
        a1.setQuestionId(11L);
        a1.setSelectedOption("A");

        when(assignmentResilienceClient.getMcqQuestions(100L))
                .thenReturn(CompletableFuture.completedFuture(List.of(q1)));

        when(submissionAnswerResilienceClient.getMcqAnswers(1L))
                .thenReturn(CompletableFuture.completedFuture(List.of(a1)));

        when(assignmentResilienceClient.getAssignment(100L))
                .thenReturn(CompletableFuture.completedFuture(null));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.autoEvaluateFromSubmissionEvent(1L));

        assertTrue(ex.getMessage().contains("Assignment not found"));
    }

    // ---------------- UPDATE EVALUATION ----------------

    @Test
    void updateEvaluation_shouldUpdateSuccessfully() {

        EvaluationEntity evaluation = new EvaluationEntity();
        evaluation.setId(1L);
        evaluation.setTeacherId(500L);

        when(evaluationRepository.findById(1L))
                .thenReturn(Optional.of(evaluation));

        when(evaluationRepository.save(any(EvaluationEntity.class)))
                .thenReturn(evaluation);

        UpdateEvaluationRequest request = new UpdateEvaluationRequest();
        request.setMarksObtained(9);
        request.setTotalMarks(10);
        request.setFeedback("Updated");

        EvaluationEntity result = evaluationService.updateEvaluation(1L, 500L, request);

        assertNotNull(result);
        verify(evaluationRepository, times(1)).save(evaluation);
    }

    @Test
    void updateEvaluation_shouldThrowIfNotOwnerTeacher() {

        EvaluationEntity evaluation = new EvaluationEntity();
        evaluation.setId(1L);
        evaluation.setTeacherId(999L);

        when(evaluationRepository.findById(1L))
                .thenReturn(Optional.of(evaluation));

        UpdateEvaluationRequest request = new UpdateEvaluationRequest();
        request.setMarksObtained(9);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.updateEvaluation(1L, 500L, request));

        assertEquals("You cannot update someone else's evaluation", ex.getMessage());
    }

    // ---------------- DELETE EVALUATION ----------------

    @Test
    void deleteEvaluation_shouldDeleteSuccessfully() {

        EvaluationEntity evaluation = new EvaluationEntity();
        evaluation.setId(1L);
        evaluation.setTeacherId(500L);

        when(evaluationRepository.findById(1L))
                .thenReturn(Optional.of(evaluation));

        evaluationService.deleteEvaluation(1L, 500L);

        verify(evaluationRepository, times(1)).delete(evaluation);
    }

    @Test
    void deleteEvaluation_shouldThrowIfNotOwnerTeacher() {

        EvaluationEntity evaluation = new EvaluationEntity();
        evaluation.setId(1L);
        evaluation.setTeacherId(999L);

        when(evaluationRepository.findById(1L))
                .thenReturn(Optional.of(evaluation));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> evaluationService.deleteEvaluation(1L, 500L));

        assertEquals("You cannot delete someone else's evaluation", ex.getMessage());
    }
}
