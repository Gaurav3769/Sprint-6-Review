package com.school.assignmentservice.service;

import com.school.assignmentservice.client.AcademicClient;
import com.school.assignmentservice.dto.*;
import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.entity.AssignmentTargetEntity;
import com.school.assignmentservice.entity.McqQuestionEntity;
import com.school.assignmentservice.event.AssignmentCreatedEvent;
import com.school.assignmentservice.event.AssignmentUpdatedEvent;
import com.school.assignmentservice.kafka.AssignmentEventProducer;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.AssignmentTargetRepository;
import com.school.assignmentservice.repository.McqQuestionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentTargetRepository targetRepository;

    @Mock
    private AcademicClient academicClient;

    @Mock
    private McqQuestionRepository mcqQuestionRepository;

    @Mock
    private AssignmentEventProducer assignmentEventProducer;

    @InjectMocks
    private AssignmentService assignmentService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // set uploadDir manually (because @Value won't work in unit tests)
        ReflectionTestUtils.setField(assignmentService, "uploadDir", "uploads");
    }

    // ---------------- CREATE ASSIGNMENT ----------------

    @Test
    void createAssignment_shouldCreateSuccessfully() {

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Java Assignment");
        request.setDescription("OOP Concepts");
        request.setType("TEXT");
        request.setDueDate(new Date());

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(1L);
        saved.setTitle("Java Assignment");
        saved.setTeacherId(10L);

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        AssignmentEntity result = assignmentService.createAssignment(request, 10L);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(assignmentRepository, times(1)).save(any(AssignmentEntity.class));
        verify(assignmentEventProducer, times(1)).publishAssignmentCreated(any(AssignmentCreatedEvent.class));
    }

    @Test
    void createAssignment_shouldCreateTargetsSuccessfully() {

        AssignmentTargetRequest t1 = new AssignmentTargetRequest();
        t1.setTargetType("SECTION");
        t1.setTargetId(5L);

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("DSA Assignment");
        request.setType("TEXT");
        request.setTargets(List.of(t1));

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(2L);

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        AssignmentEntity result = assignmentService.createAssignment(request, 20L);

        assertNotNull(result);
        verify(targetRepository, times(1)).save(any(AssignmentTargetEntity.class));
    }

    @Test
    void createAssignment_shouldAssignToAllSectionsWhenTargetIsClassAllSections() {

        AssignmentTargetRequest t1 = new AssignmentTargetRequest();
        t1.setTargetType("CLASS_ALL_SECTIONS");
        t1.setTargetId(100L);

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Spring Assignment");
        request.setType("TEXT");
        request.setTargets(List.of(t1));

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(3L);

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        when(academicClient.getSectionIdsByClass(100L))
                .thenReturn(Mono.just(List.of(1L, 2L, 3L)));

        AssignmentEntity result = assignmentService.createAssignment(request, 30L);

        assertNotNull(result);

        verify(targetRepository, times(3)).save(any(AssignmentTargetEntity.class));
    }

    @Test
    void createAssignment_shouldThrowIfNoSectionsFoundForClassAllSections() {

        AssignmentTargetRequest t1 = new AssignmentTargetRequest();
        t1.setTargetType("CLASS_ALL_SECTIONS");
        t1.setTargetId(100L);

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Assignment");
        request.setType("TEXT");
        request.setTargets(List.of(t1));

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(3L);

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        when(academicClient.getSectionIdsByClass(100L))
                .thenReturn(Mono.just(List.of()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.createAssignment(request, 30L));

        assertEquals("No sections found for this class", ex.getMessage());
    }

    // ---------------- CREATE PDF ASSIGNMENT ----------------

    @Test
    void createPdfAssignment_shouldCreateSuccessfully() {

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("PDF Assignment");
        request.setDescription("Upload PDF");
        request.setDueDate(new Date());

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "Dummy PDF Data".getBytes()
        );

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(10L);
        saved.setTitle("PDF Assignment");

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        AssignmentEntity result = assignmentService.createPdfAssignment(request, file, 5L);

        assertNotNull(result);
        assertEquals(10L, result.getId());

        verify(assignmentEventProducer, times(1)).publishAssignmentCreated(any(AssignmentCreatedEvent.class));
    }

    // ---------------- CREATE MCQ ASSIGNMENT ----------------

    @Test
    void createMcqAssignment_shouldCreateSuccessfullyWithQuestions() {

        McqQuestionRequest q1 = new McqQuestionRequest();
        q1.setQuestion("What is JVM?");
        q1.setOptionA("Java Virtual Machine");
        q1.setOptionB("Java Variable Method");
        q1.setOptionC("None");
        q1.setOptionD("All");
        q1.setCorrectOption("A");

        CreateMcqAssignmentRequest request = new CreateMcqAssignmentRequest();
        request.setTitle("MCQ Test");
        request.setDescription("Java MCQ");
        request.setDueDate(new Date());
        request.setQuestions(List.of(q1));

        AssignmentEntity saved = new AssignmentEntity();
        saved.setId(50L);

        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(saved);

        AssignmentEntity result = assignmentService.createMcqAssignment(request, 99L);

        assertNotNull(result);
        assertEquals(50L, result.getId());

        verify(mcqQuestionRepository, times(1)).save(any(McqQuestionEntity.class));
        verify(assignmentEventProducer, times(1)).publishAssignmentCreated(any(AssignmentCreatedEvent.class));
    }

    // ---------------- UPDATE ASSIGNMENT ----------------

    @Test
    void updateAssignment_shouldUpdateSuccessfully() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(10L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(assignmentRepository.save(any(AssignmentEntity.class))).thenReturn(existing);

        UpdateAssignmentRequest request = new UpdateAssignmentRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Desc");
        request.setType("TEXT");
        request.setDueDate(new Date());

        AssignmentEntity result = assignmentService.updateAssignment(1L, 10L, request);

        assertNotNull(result);

        verify(assignmentEventProducer, times(1)).publishAssignmentUpdated(any(AssignmentUpdatedEvent.class));
    }

    @Test
    void updateAssignment_shouldThrowIfNotOwnerTeacher() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(99L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));

        UpdateAssignmentRequest request = new UpdateAssignmentRequest();
        request.setTitle("Updated Title");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.updateAssignment(1L, 10L, request));

        assertEquals("You cannot update someone else's assignment", ex.getMessage());
    }

    @Test
    void updateAssignment_shouldThrowIfAssignmentNotFound() {

        when(assignmentRepository.findById(1L)).thenReturn(Optional.empty());

        UpdateAssignmentRequest request = new UpdateAssignmentRequest();
        request.setTitle("Updated Title");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.updateAssignment(1L, 10L, request));

        assertEquals("Assignment not found", ex.getMessage());
    }

    // ---------------- UPDATE TARGETS ----------------

    @Test
    void updateTargets_shouldUpdateSuccessfully() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(10L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));

        AssignmentTargetRequest t1 = new AssignmentTargetRequest();
        t1.setTargetType("SECTION");
        t1.setTargetId(2L);

        UpdateAssignmentTargetsRequest request = new UpdateAssignmentTargetsRequest();
        request.setTargets(List.of(t1));

        assignmentService.updateTargets(1L, 10L, request);

        verify(targetRepository, times(1)).deleteByAssignmentId(1L);
        verify(targetRepository, times(1)).save(any(AssignmentTargetEntity.class));
    }

    @Test
    void updateTargets_shouldThrowIfNotOwnerTeacher() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(99L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));

        UpdateAssignmentTargetsRequest request = new UpdateAssignmentTargetsRequest();

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.updateTargets(1L, 10L, request));

        assertEquals("You cannot update someone else's assignment", ex.getMessage());
    }

    // ---------------- DELETE ASSIGNMENT ----------------

    @Test
    void deleteAssignment_shouldDeleteSuccessfully() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(10L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));

        assignmentService.deleteAssignment(1L, 10L);

        verify(targetRepository, times(1)).deleteByAssignmentId(1L);
        verify(mcqQuestionRepository, times(1)).deleteByAssignmentId(1L);
        verify(assignmentRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteAssignment_shouldThrowIfNotOwnerTeacher() {

        AssignmentEntity existing = new AssignmentEntity();
        existing.setId(1L);
        existing.setTeacherId(99L);

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(existing));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.deleteAssignment(1L, 10L));

        assertEquals("You cannot delete someone else's assignment", ex.getMessage());
    }

    // ---------------- MCQ UPDATE/DELETE ----------------

    @Test
    void updateMcq_shouldUpdateSuccessfully() {

        McqQuestionEntity mcq = new McqQuestionEntity();
        mcq.setId(1L);

        when(mcqQuestionRepository.findById(1L)).thenReturn(Optional.of(mcq));
        when(mcqQuestionRepository.save(any(McqQuestionEntity.class))).thenReturn(mcq);

        UpdateMcqRequest request = new UpdateMcqRequest();
        request.setQuestion("Updated Q");
        request.setOptionA("A");
        request.setOptionB("B");
        request.setOptionC("C");
        request.setOptionD("D");
        request.setCorrectOption("A");

        McqQuestionEntity result = assignmentService.updateMcq(1L, request);

        assertNotNull(result);
        verify(mcqQuestionRepository, times(1)).save(mcq);
    }

    @Test
    void deleteMcq_shouldDeleteSuccessfully() {

        McqQuestionEntity mcq = new McqQuestionEntity();
        mcq.setId(1L);

        when(mcqQuestionRepository.findById(1L)).thenReturn(Optional.of(mcq));

        assignmentService.deleteMcq(1L);

        verify(mcqQuestionRepository, times(1)).delete(mcq);
    }

    @Test
    void getMcqAnswers_shouldReturnAnswersSuccessfully() {

        McqQuestionEntity q1 = new McqQuestionEntity();
        q1.setId(1L);
        q1.setCorrectOption("A");

        when(mcqQuestionRepository.findByAssignmentId(10L))
                .thenReturn(List.of(q1));

        List<McqAnswerResponse> answers = assignmentService.getMcqAnswers(10L);

        assertNotNull(answers);
        assertEquals(1, answers.size());
        assertEquals(1L, answers.get(0).getQuestionId());
        assertEquals("A", answers.get(0).getCorrectOption());
    }

    @Test
    void getMcqAnswers_shouldThrowIfNoQuestionsFound() {

        when(mcqQuestionRepository.findByAssignmentId(10L))
                .thenReturn(List.of());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> assignmentService.getMcqAnswers(10L));

        assertTrue(ex.getMessage().contains("No MCQ questions found"));
    }
}
