package com.school.submissionservice.service;

import com.school.submissionservice.client.AssignmentResilienceClient;
import com.school.submissionservice.dto.McqAnswerRequest;
import com.school.submissionservice.dto.McqSubmissionRequest;
import com.school.submissionservice.dto.StudentMcqAnswerResponse;
import com.school.submissionservice.dto.TextSubmissionRequest;
import com.school.submissionservice.entity.McqSubmissionAnswerEntity;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.event.SubmissionCreatedEvent;
import com.school.submissionservice.exception.ResourceNotFoundException;
import com.school.submissionservice.kafka.SubmissionEventProducer;
import com.school.submissionservice.repository.McqSubmissionAnswerRepository;
import com.school.submissionservice.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.time.ZoneId;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final McqSubmissionAnswerRepository mcqSubmissionAnswerRepository;
    private final AssignmentResilienceClient assignmentResilienceClient;
    private final SubmissionEventProducer submissionEventProducer;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public SubmissionEntity submitText(TextSubmissionRequest request, Long studentId) {

        SubmissionEntity submission = submissionRepository
                .findByAssignmentIdAndStudentId(request.getAssignmentId(), studentId)
                .orElse(new SubmissionEntity());

        submission.setAssignmentId(request.getAssignmentId());
        submission.setStudentId(studentId);
        submission.setSubmissionType("TEXT");
        submission.setTextAnswer(request.getTextAnswer());
        submission.setSubmittedAt(new Date());

        Date dueDate = assignmentResilienceClient.getDueDate(request.getAssignmentId()).join();

        if (dueDate != null && new Date().after(dueDate)) {
            submission.setStatus("LATE");
        } else {
            submission.setStatus("SUBMITTED");
        }

        SubmissionEntity saved = submissionRepository.save(submission);

        LocalDateTime submittedAt = saved.getSubmittedAt()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        SubmissionCreatedEvent event = new SubmissionCreatedEvent(
                saved.getId(),
                saved.getAssignmentId(),
                saved.getStudentId(),
                saved.getSubmissionType(),
                submittedAt,
                saved.getStatus()
        );

        submissionEventProducer.publishSubmissionCreated(event);

        return saved;
    }

    public SubmissionEntity submitFile(Long assignmentId, MultipartFile file, Long studentId) {

        try {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir, fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());

            SubmissionEntity submission = submissionRepository
                    .findByAssignmentIdAndStudentId(assignmentId, studentId)
                    .orElse(new SubmissionEntity());

            submission.setAssignmentId(assignmentId);
            submission.setStudentId(studentId);
            submission.setSubmissionType("FILE");
            submission.setFileName(fileName);
            submission.setFileUrl("/submissions/files/" + fileName);
            submission.setSubmittedAt(new Date());

            Date dueDate = assignmentResilienceClient.getDueDate(assignmentId).join();

            if (dueDate != null && new Date().after(dueDate)) {
                submission.setStatus("LATE");
            } else {
                submission.setStatus("SUBMITTED");
            }

            SubmissionEntity saved = submissionRepository.save(submission);

            LocalDateTime submittedAt = saved.getSubmittedAt()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            SubmissionCreatedEvent event = new SubmissionCreatedEvent(
                    saved.getId(),
                    saved.getAssignmentId(),
                    saved.getStudentId(),
                    saved.getSubmissionType(),
                    submittedAt,
                    saved.getStatus()
            );

            submissionEventProducer.publishSubmissionCreated(event);

            return saved;

        } catch (Exception e) {
            throw new RuntimeException("File submission failed: " + e.getMessage());
        }
    }

    public SubmissionEntity submitMcq(McqSubmissionRequest request, Long studentId) {

        SubmissionEntity submission = submissionRepository
                .findByAssignmentIdAndStudentId(request.getAssignmentId(), studentId)
                .orElse(new SubmissionEntity());

        submission.setAssignmentId(request.getAssignmentId());
        submission.setStudentId(studentId);
        submission.setSubmissionType("MCQ");
        submission.setSubmittedAt(new Date());

        Date dueDate = assignmentResilienceClient.getDueDate(request.getAssignmentId()).join();

        if (dueDate != null && new Date().after(dueDate)) {
            submission.setStatus("LATE");
        } else {
            submission.setStatus("SUBMITTED");
        }

        SubmissionEntity saved = submissionRepository.save(submission);

        LocalDateTime submittedAt = saved.getSubmittedAt()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        if (request.getAnswers() != null) {
            for (McqAnswerRequest ans : request.getAnswers()) {

                McqSubmissionAnswerEntity entity = new McqSubmissionAnswerEntity();
                entity.setSubmissionId(saved.getId());
                entity.setQuestionId(ans.getQuestionId());
                entity.setSelectedOption(ans.getSelectedOption());

                mcqSubmissionAnswerRepository.save(entity);
            }
        }

        SubmissionCreatedEvent event = new SubmissionCreatedEvent(
                saved.getId(),
                saved.getAssignmentId(),
                saved.getStudentId(),
                saved.getSubmissionType(),
                submittedAt,
                saved.getStatus()
        );

        submissionEventProducer.publishSubmissionCreated(event);

        return saved;
    }

    public List<SubmissionEntity> getAllSubmissionsOfTeacher(Long teacherId) {

        List<Long> assignmentIds = assignmentResilienceClient.getAssignmentIdsByTeacher(teacherId).join();

        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }

        return submissionRepository.findByAssignmentIdIn(assignmentIds , Sort.by(Sort.Direction.DESC , "submittedAt"));
    }

    public List<SubmissionEntity> getAllSubmissionsOfTeacherByStatus(Long teacherId, String status) {

        List<Long> assignmentIds = assignmentResilienceClient.getAssignmentIdsByTeacher(teacherId).join();

        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }

        return submissionRepository.findByAssignmentIdInAndStatusIgnoreCase(assignmentIds, status);
    }

    public List<StudentMcqAnswerResponse> getStudentMcqAnswers(Long submissionId) {

        List<McqSubmissionAnswerEntity> answers =
                mcqSubmissionAnswerRepository.findBySubmissionId(submissionId);

        if (answers == null || answers.isEmpty()) {
            throw new ResourceNotFoundException("No MCQ answers found for submissionId: " + submissionId);
        }

        List<StudentMcqAnswerResponse> responseList = new ArrayList<>();

        for (McqSubmissionAnswerEntity a : answers) {
            StudentMcqAnswerResponse res = new StudentMcqAnswerResponse();
            res.setQuestionId(a.getQuestionId());
            res.setSelectedOption(a.getSelectedOption());
            responseList.add(res);
        }

        return responseList;
    }

    public List<SubmissionEntity> getSubmissionsOfStudent(Long teacherId, Long studentId) {

        List<Long> assignmentIds =
                assignmentResilienceClient.getAssignmentIdsByTeacher(teacherId).join();

        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }

        return submissionRepository
                .findByStudentIdAndAssignmentIdInOrderBySubmittedAtDesc(studentId, assignmentIds);
    }

}
