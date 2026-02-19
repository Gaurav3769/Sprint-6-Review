package com.school.submissionservice.kafka;

import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.event.EvaluationCompletedEvent;
import com.school.submissionservice.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EvaluationConsumer {

    private final SubmissionRepository submissionRepository;

    @KafkaListener(topics = KafkaTopics.EVALUATION_COMPLETED, groupId = "submission-group-v6")
    public void consumeEvaluationCompleted(EvaluationCompletedEvent event) {

        try {
            log.info("Received evaluation.completed event: {}", event);

            SubmissionEntity submission = submissionRepository.findById(event.getSubmissionId())
                    .orElse(null);

            if (submission == null) {
                log.warn("Submission not found for submissionId={}", event.getSubmissionId());
                return;
            }

            // update submission after evaluation
            submission.setStatus("EVALUATED");
            submission.setMarksObtained(event.getMarksObtained());
            submission.setTotalMarks(Double.valueOf(event.getTotalMarks()));
            submission.setFeedback(event.getFeedback());
            submission.setEvaluatedAt(event.getEvaluatedAt());

            submissionRepository.save(submission);

            log.info("Submission updated successfully after evaluation. submissionId={}",
                    event.getSubmissionId());

        } catch (Exception e) {
            log.error("Error while consuming evaluation.completed event: {}", event, e);
        }
    }
}
