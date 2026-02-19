package com.school.assignmentservice.service;

import com.school.assignmentservice.client.AcademicClient;
import com.school.assignmentservice.dto.*;
import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.entity.AssignmentTargetEntity;
import com.school.assignmentservice.entity.McqQuestionEntity;
import com.school.assignmentservice.event.AssignmentCreatedEvent;
import com.school.assignmentservice.event.AssignmentUpdatedEvent;
import com.school.assignmentservice.exception.BadRequestException;
import com.school.assignmentservice.exception.ResourceNotFoundException;
import com.school.assignmentservice.kafka.AssignmentEventProducer;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.AssignmentTargetRepository;
import com.school.assignmentservice.repository.McqQuestionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentTargetRepository targetRepository;
    private final AcademicClient academicClient;
    private final McqQuestionRepository mcqQuestionRepository;

    private final AssignmentEventProducer assignmentEventProducer;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public AssignmentEntity createAssignment(CreateAssignmentRequest request, Long teacherId) {

        AssignmentEntity assignment = new AssignmentEntity();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setType(request.getType());
        assignment.setDueDate(request.getDueDate());
        assignment.setTeacherId(teacherId);

        AssignmentEntity saved = assignmentRepository.save(assignment);

        if (request.getTargets() != null) {
            for (AssignmentTargetRequest t : request.getTargets()) {

                if ("CLASS_ALL_SECTIONS".equalsIgnoreCase(t.getTargetType())) {

                    List<Long> sectionIds = academicClient
                            .getSectionIdsByClass(t.getTargetId())
                            .block();

                    if (sectionIds == null || sectionIds.isEmpty()) {
                        throw new ResourceNotFoundException("No sections found for this class");
                    }

                    for (Long sectionId : sectionIds) {
                        AssignmentTargetEntity target = new AssignmentTargetEntity();
                        target.setAssignmentId(saved.getId());
                        target.setTargetType("SECTION");
                        target.setTargetId(sectionId);

                        targetRepository.save(target);
                    }

                    continue;
                }

                AssignmentTargetEntity target = new AssignmentTargetEntity();
                target.setAssignmentId(saved.getId());
                target.setTargetType(t.getTargetType());
                target.setTargetId(t.getTargetId());

                targetRepository.save(target);
            }
        }

        AssignmentCreatedEvent event = new AssignmentCreatedEvent();
        event.setAssignmentId(saved.getId());
        event.setTitle(saved.getTitle());
        event.setType(saved.getType());
        event.setDueDate(convertToLocalDateTime(saved.getDueDate()));
        event.setCreatedBy(saved.getTeacherId());
        event.setCreatedAt(LocalDateTime.now());

        assignmentEventProducer.publishAssignmentCreated(event);

        return saved;
    }

    public AssignmentEntity createPdfAssignment(CreateAssignmentRequest request,
                                                MultipartFile file,
                                                Long teacherId) {

        try {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir, fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());

            AssignmentEntity assignment = new AssignmentEntity();
            assignment.setTitle(request.getTitle());
            assignment.setDescription(request.getDescription());
            assignment.setType("PDF");
            assignment.setDueDate(request.getDueDate());
            assignment.setTeacherId(teacherId);

            assignment.setFileName(fileName);
            assignment.setFileUrl("/assignments/files/" + fileName);

            AssignmentEntity saved = assignmentRepository.save(assignment);

            if (request.getTargets() != null) {
                for (AssignmentTargetRequest t : request.getTargets()) {
                    AssignmentTargetEntity target = new AssignmentTargetEntity();
                    target.setAssignmentId(saved.getId());
                    target.setTargetType(t.getTargetType());
                    target.setTargetId(t.getTargetId());

                    targetRepository.save(target);
                }
            }

            AssignmentCreatedEvent event = new AssignmentCreatedEvent();
            event.setAssignmentId(saved.getId());
            event.setTitle(saved.getTitle());
            event.setType(saved.getType());
            event.setDueDate(convertToLocalDateTime(saved.getDueDate()));
            event.setCreatedBy(saved.getTeacherId());
            event.setCreatedAt(LocalDateTime.now());

            assignmentEventProducer.publishAssignmentCreated(event);

            return saved;

        } catch (Exception e) {
            throw new BadRequestException("File upload failed: " + e.getMessage());
        }
    }

    public AssignmentEntity createMcqAssignment(CreateMcqAssignmentRequest request, Long teacherId) {

        AssignmentEntity assignment = new AssignmentEntity();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setType("MCQ");
        assignment.setDueDate(request.getDueDate());
        assignment.setTeacherId(teacherId);

        AssignmentEntity saved = assignmentRepository.save(assignment);

        if (request.getTargets() != null) {
            for (AssignmentTargetRequest t : request.getTargets()) {
                AssignmentTargetEntity target = new AssignmentTargetEntity();
                target.setAssignmentId(saved.getId());
                target.setTargetType(t.getTargetType());
                target.setTargetId(t.getTargetId());

                targetRepository.save(target);
            }
        }

        if (request.getQuestions() != null) {
            for (McqQuestionRequest q : request.getQuestions()) {

                McqQuestionEntity question = new McqQuestionEntity();
                question.setAssignmentId(saved.getId());
                question.setQuestion(q.getQuestion());
                question.setOptionA(q.getOptionA());
                question.setOptionB(q.getOptionB());
                question.setOptionC(q.getOptionC());
                question.setOptionD(q.getOptionD());
                question.setCorrectOption(q.getCorrectOption());

                mcqQuestionRepository.save(question);
            }
        }

        AssignmentCreatedEvent event = new AssignmentCreatedEvent();
        event.setAssignmentId(saved.getId());
        event.setTitle(saved.getTitle());
        event.setType(saved.getType());
        event.setDueDate(convertToLocalDateTime(saved.getDueDate()));
        event.setCreatedBy(saved.getTeacherId());
        event.setCreatedAt(LocalDateTime.now());

        assignmentEventProducer.publishAssignmentCreated(event);

        return saved;
    }

    public AssignmentEntity updateAssignment(Long assignmentId, Long teacherId, UpdateAssignmentRequest request) {

        AssignmentEntity assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("You cannot update someone else's assignment");
        }

        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setType(request.getType());
        assignment.setDueDate(request.getDueDate());

        AssignmentEntity updated = assignmentRepository.save(assignment);

        List<String> updatedFields = new ArrayList<>();

        if (request.getTitle() != null) updatedFields.add("title");
        if (request.getDescription() != null) updatedFields.add("description");
        if (request.getType() != null) updatedFields.add("type");
        if (request.getDueDate() != null) updatedFields.add("dueDate");

        AssignmentUpdatedEvent event = new AssignmentUpdatedEvent();
        event.setAssignmentId(updated.getId());
        event.setUpdatedFields(updatedFields);
        event.setUpdatedBy(teacherId);
        event.setUpdatedAt(LocalDateTime.now());

        assignmentEventProducer.publishAssignmentUpdated(event);


        return updated;
    }

    @Transactional
    public AssignmentEntity updatePdfAssignment(CreateAssignmentRequest request,
                                                MultipartFile file,
                                                Long teacherId,
                                                Long assignmentId) {

        try {
            AssignmentEntity assignment = assignmentRepository.findById(assignmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

            if (!assignment.getTeacherId().equals(teacherId)) {
                throw new RuntimeException("You cannot update someone else's assignment");
            }

            // upload new file
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir, fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());

            // update assignment fields
            assignment.setTitle(request.getTitle());
            assignment.setDescription(request.getDescription());
            assignment.setType("PDF");
            assignment.setDueDate(request.getDueDate());

            assignment.setFileName(fileName);
            assignment.setFileUrl("/assignments/files/" + fileName);

            AssignmentEntity updated = assignmentRepository.save(assignment);

            targetRepository.deleteByAssignmentId(updated.getId());

            if (request.getTargets() != null) {
                for (AssignmentTargetRequest t : request.getTargets()) {
                    AssignmentTargetEntity target = new AssignmentTargetEntity();
                    target.setAssignmentId(updated.getId());
                    target.setTargetType(t.getTargetType());
                    target.setTargetId(t.getTargetId());
                    targetRepository.save(target);
                }
            }

            return updated;

        } catch (Exception e) {
            throw new BadRequestException("PDF update failed: " + e.getMessage());
        }
    }


    public void updateTargets(Long assignmentId, Long teacherId, UpdateAssignmentTargetsRequest request) {

        AssignmentEntity assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("You cannot update someone else's assignment");
        }

        targetRepository.deleteByAssignmentId(assignmentId);

        if (request.getTargets() != null) {
            for (AssignmentTargetRequest t : request.getTargets()) {
                AssignmentTargetEntity target = new AssignmentTargetEntity();
                target.setAssignmentId(assignmentId);
                target.setTargetType(t.getTargetType());
                target.setTargetId(t.getTargetId());
                targetRepository.save(target);
            }
        }
    }

    @Transactional
    public void deleteAssignment(Long assignmentId, Long teacherId) {

        AssignmentEntity assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("You cannot delete someone else's assignment");
        }

        targetRepository.deleteByAssignmentId(assignmentId);
        mcqQuestionRepository.deleteByAssignmentId(assignmentId);

        assignmentRepository.deleteById(assignmentId);
    }

    public McqQuestionEntity updateMcq(Long questionId, UpdateMcqRequest request) {

        McqQuestionEntity mcq = mcqQuestionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("MCQ not found"));

        mcq.setQuestion(request.getQuestion());
        mcq.setOptionA(request.getOptionA());
        mcq.setOptionB(request.getOptionB());
        mcq.setOptionC(request.getOptionC());
        mcq.setOptionD(request.getOptionD());
        mcq.setCorrectOption(request.getCorrectOption());

        return mcqQuestionRepository.save(mcq);
    }

    public void deleteMcq(Long questionId) {

        McqQuestionEntity mcq = mcqQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("MCQ not found"));

        mcqQuestionRepository.delete(mcq);
    }

    public List<McqAnswerResponse> getMcqAnswers(Long assignmentId) {

        List<McqQuestionEntity> questions = mcqQuestionRepository.findByAssignmentId(assignmentId);

        if (questions == null || questions.isEmpty()) {
            throw new ResourceNotFoundException("No MCQ questions found for assignmentId: " + assignmentId);
        }

        List<McqAnswerResponse> responseList = new ArrayList<>();

        for (McqQuestionEntity q : questions) {
            McqAnswerResponse res = new McqAnswerResponse();
            res.setQuestionId(q.getId());
            res.setCorrectOption(q.getCorrectOption());
            responseList.add(res);
        }

        return responseList;
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
