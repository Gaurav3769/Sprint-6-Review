package com.school.submissionservice.service;

import com.school.submissionservice.client.AssignmentResilienceClient;
import com.school.submissionservice.dto.*;
import com.school.submissionservice.entity.McqSubmissionAnswerEntity;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.event.SubmissionCreatedEvent;
import com.school.submissionservice.kafka.SubmissionEventProducer;
import com.school.submissionservice.repository.McqSubmissionAnswerRepository;
import com.school.submissionservice.repository.SubmissionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private McqSubmissionAnswerRepository mcqSubmissionAnswerRepository;

    @Mock
    private AssignmentResilienceClient assignmentResilienceClient;

    @Mock
    private SubmissionEventProducer submissionEventProducer;

    @InjectMocks
    private SubmissionService submissionService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // set uploadDir manually because @Value doesn't work in unit test
        ReflectionTestUtils.setField(submissionService, "uploadDir", "uploads");
    }

    // ---------------- TEXT SUBMISSION ----------------

    @Test
    void submitText_shouldSubmitSuccessfullyAndSetSubmittedStatus() {

        TextSubmissionRequest request = new TextSubmissionRequest();
        request.setAssignmentId(1L);
        request.setTextAnswer("My Answer");

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        Date futureDueDate = new Date(System.currentTimeMillis() + 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(futureDueDate));

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(100L);
        saved.setAssignmentId(1L);
        saved.setStudentId(10L);
        saved.setSubmissionType("TEXT");
        saved.setStatus("SUBMITTED");
        saved.setSubmittedAt(new Date());

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(saved);

        SubmissionEntity result = submissionService.submitText(request, 10L);

        assertNotNull(result);
        assertEquals("SUBMITTED", result.getStatus());
        assertEquals("TEXT", result.getSubmissionType());

        verify(submissionEventProducer, times(1)).publishSubmissionCreated(any(SubmissionCreatedEvent.class));
    }

    @Test
    void submitText_shouldMarkLateIfPastDueDate() {

        TextSubmissionRequest request = new TextSubmissionRequest();
        request.setAssignmentId(1L);
        request.setTextAnswer("Late Answer");

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        Date pastDueDate = new Date(System.currentTimeMillis() - 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(pastDueDate));

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(101L);
        saved.setStatus("LATE");
        saved.setSubmissionType("TEXT");
        saved.setSubmittedAt(new Date());

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(saved);

        SubmissionEntity result = submissionService.submitText(request, 10L);

        assertNotNull(result);
        assertEquals("LATE", result.getStatus());
    }

    @Test
    void submitText_shouldUpdateExistingSubmissionIfAlreadyPresent() {

        TextSubmissionRequest request = new TextSubmissionRequest();
        request.setAssignmentId(1L);
        request.setTextAnswer("Updated Answer");

        SubmissionEntity existing = new SubmissionEntity();
        existing.setId(200L);

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.of(existing));

        Date futureDueDate = new Date(System.currentTimeMillis() + 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(futureDueDate));

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(existing);

        SubmissionEntity result = submissionService.submitText(request, 10L);

        assertNotNull(result);
        verify(submissionRepository, times(1)).save(existing);
    }

    // ---------------- FILE SUBMISSION ----------------

    @Test
    void submitFile_shouldSubmitSuccessfully() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "dummy content".getBytes()
        );

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        Date futureDueDate = new Date(System.currentTimeMillis() + 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(futureDueDate));

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(300L);
        saved.setSubmissionType("FILE");
        saved.setStatus("SUBMITTED");
        saved.setSubmittedAt(new Date());

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(saved);

        SubmissionEntity result = submissionService.submitFile(1L, file, 10L);

        assertNotNull(result);
        assertEquals("FILE", result.getSubmissionType());

        verify(submissionEventProducer, times(1)).publishSubmissionCreated(any(SubmissionCreatedEvent.class));
    }

    // ---------------- MCQ SUBMISSION ----------------

    @Test
    void submitMcq_shouldSubmitSuccessfullyAndSaveAnswers() {

        McqAnswerRequest ans = new McqAnswerRequest();
        ans.setQuestionId(1L);
        ans.setSelectedOption("A");

        McqSubmissionRequest request = new McqSubmissionRequest();
        request.setAssignmentId(1L);
        request.setAnswers(List.of(ans));

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        Date futureDueDate = new Date(System.currentTimeMillis() + 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(futureDueDate));

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(400L);
        saved.setSubmissionType("MCQ");
        saved.setStatus("SUBMITTED");
        saved.setSubmittedAt(new Date());

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(saved);

        SubmissionEntity result = submissionService.submitMcq(request, 10L);

        assertNotNull(result);
        assertEquals("MCQ", result.getSubmissionType());

        verify(mcqSubmissionAnswerRepository, times(1)).save(any(McqSubmissionAnswerEntity.class));
        verify(submissionEventProducer, times(1)).publishSubmissionCreated(any(SubmissionCreatedEvent.class));
    }

    @Test
    void submitMcq_shouldWorkEvenIfNoAnswersGiven() {

        McqSubmissionRequest request = new McqSubmissionRequest();
        request.setAssignmentId(1L);
        request.setAnswers(null);

        when(submissionRepository.findByAssignmentIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        Date futureDueDate = new Date(System.currentTimeMillis() + 100000);
        when(assignmentResilienceClient.getDueDate(1L))
                .thenReturn(CompletableFuture.completedFuture(futureDueDate));

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(401L);
        saved.setSubmissionType("MCQ");
        saved.setStatus("SUBMITTED");
        saved.setSubmittedAt(new Date());

        when(submissionRepository.save(any(SubmissionEntity.class))).thenReturn(saved);

        SubmissionEntity result = submissionService.submitMcq(request, 10L);

        assertNotNull(result);
        verify(mcqSubmissionAnswerRepository, never()).save(any());
    }

    // ---------------- TEACHER VIEW SUBMISSIONS ----------------

    @Test
    void getAllSubmissionsOfTeacher_shouldReturnEmptyIfNoAssignments() {

        when(assignmentResilienceClient.getAssignmentIdsByTeacher(99L))
                .thenReturn(CompletableFuture.completedFuture(List.of()));

        List<SubmissionEntity> result = submissionService.getAllSubmissionsOfTeacher(99L);

        assertNotNull(result);
        assertEquals(0, result.size());

        verify(submissionRepository, never()).findByAssignmentIdIn(anyList());
    }


    @Test
    void getAllSubmissionsOfTeacherByStatus_shouldReturnFilteredSubmissions() {

        when(assignmentResilienceClient.getAssignmentIdsByTeacher(99L))
                .thenReturn(CompletableFuture.completedFuture(List.of(1L, 2L)));

        when(submissionRepository.findByAssignmentIdInAndStatusIgnoreCase(List.of(1L, 2L), "LATE"))
                .thenReturn(List.of(new SubmissionEntity(), new SubmissionEntity()));

        List<SubmissionEntity> result = submissionService.getAllSubmissionsOfTeacherByStatus(99L, "LATE");

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // ---------------- GET STUDENT MCQ ANSWERS ----------------

    @Test
    void getStudentMcqAnswers_shouldReturnAnswersSuccessfully() {

        McqSubmissionAnswerEntity a1 = new McqSubmissionAnswerEntity();
        a1.setQuestionId(1L);
        a1.setSelectedOption("A");

        when(mcqSubmissionAnswerRepository.findBySubmissionId(500L))
                .thenReturn(List.of(a1));

        List<StudentMcqAnswerResponse> result = submissionService.getStudentMcqAnswers(500L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getQuestionId());
        assertEquals("A", result.get(0).getSelectedOption());
    }

    @Test
    void getStudentMcqAnswers_shouldThrowIfNoAnswersFound() {

        when(mcqSubmissionAnswerRepository.findBySubmissionId(500L))
                .thenReturn(List.of());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> submissionService.getStudentMcqAnswers(500L));

        assertTrue(ex.getMessage().contains("No MCQ answers found"));
    }
}
