package com.school.submissionservice.kafka;

import com.school.submissionservice.event.SubmissionCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubmissionEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishSubmissionCreated(SubmissionCreatedEvent event) {
        kafkaTemplate.send(KafkaTopics.SUBMISSION_CREATED, event);
    }
}
