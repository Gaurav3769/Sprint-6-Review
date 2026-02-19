package com.school.evaluationservice.kafka;

import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.event.EvaluationCompletedEvent;
import com.school.evaluationservice.event.SubmissionCreatedEvent;
import com.school.evaluationservice.repository.EvaluationRepository;
import com.school.evaluationservice.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
@RequiredArgsConstructor
public class SubmissionConsumer {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationEventProducer evaluationEventProducer;
    private final EvaluationService evaluationService;

    @KafkaListener(topics = KafkaTopics.SUBMISSION_CREATED, groupId = "evaluation-group-v2")
    public void consumeSubmissionCreated(SubmissionCreatedEvent event) {

        try {
            log.info("Received submission.created event: {}", event);

            if ("MCQ".equalsIgnoreCase(event.getSubmissionType())) {

                EvaluationEntity saved = evaluationService
                        .autoEvaluateFromSubmissionEvent(event.getSubmissionId());

                EvaluationCompletedEvent completedEvent = new EvaluationCompletedEvent();
                completedEvent.setEvaluationId(saved.getId());
                completedEvent.setAssignmentId(saved.getAssignmentId());
                completedEvent.setSubmissionId(saved.getSubmissionId());
                completedEvent.setStudentId(saved.getStudentId());
                completedEvent.setTeacherId(saved.getTeacherId());
                completedEvent.setMarksObtained(saved.getMarksObtained());
                completedEvent.setTotalMarks(saved.getTotalMarks());
                completedEvent.setFeedback(saved.getFeedback());
                completedEvent.setStatus(saved.getStatus());
                completedEvent.setEvaluatedAt(saved.getEvaluatedAt());

                evaluationEventProducer.publishEvaluationCompleted(completedEvent);

                log.info("MCQ Auto Evaluation Completed: submissionId={}, marks={}/{}",
                        saved.getSubmissionId(), saved.getMarksObtained(), saved.getTotalMarks());
            }

            // =================== MANUAL EVALUATION (TEXT/PDF) ===================
            else {
                EvaluationEntity evaluation = new EvaluationEntity();
                evaluation.setAssignmentId(event.getAssignmentId());
                evaluation.setSubmissionId(event.getSubmissionId());
                evaluation.setStudentId(event.getStudentId());

                // Teacher will evaluate later manually
                evaluation.setTeacherId(null);

                evaluation.setMarksObtained(null);
                evaluation.setTotalMarks(null);
                evaluation.setFeedback(null);

                evaluation.setStatus("PENDING");
                evaluation.setEvaluatedAt(new Date());

                evaluationRepository.save(evaluation);

                log.info("Manual evaluation pending stored for submissionId={}", event.getSubmissionId());
            }

        } catch (Exception e) {
            log.error("Error while consuming submission.created event: {}", event, e);
        }
    }
}
