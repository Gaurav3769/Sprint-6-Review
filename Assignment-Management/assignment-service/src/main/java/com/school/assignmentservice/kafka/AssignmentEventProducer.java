package com.school.assignmentservice.kafka;

import com.school.assignmentservice.event.AssignmentCreatedEvent;
import com.school.assignmentservice.event.AssignmentUpdatedEvent;
import com.school.assignmentservice.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssignmentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public void publishAssignmentCreated(AssignmentCreatedEvent event) {
        kafkaTemplate.send(KafkaTopics.ASSIGNMENT_CREATED, event);
    }

    public void publishAssignmentUpdated(AssignmentUpdatedEvent event) {
        kafkaTemplate.send(KafkaTopics.ASSIGNMENT_UPDATED, event);
    }
}
