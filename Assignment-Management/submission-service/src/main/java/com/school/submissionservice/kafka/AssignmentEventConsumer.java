package com.school.submissionservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.school.submissionservice.entity.AssignmentSnapshot;
import com.school.submissionservice.event.AssignmentCreatedEvent;
import com.school.submissionservice.event.AssignmentUpdatedEvent;
import com.school.submissionservice.repository.AssignmentSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AssignmentEventConsumer {

    private final AssignmentSnapshotRepository assignmentSnapshotRepository;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @KafkaListener(topics = "assignment.created", groupId = "submission-group-v6")
    public void consumeAssignmentCreated(String message) {

        try {
            log.info("Raw assignment.created message: {}", message);

            AssignmentCreatedEvent event =
                    objectMapper.readValue(message, AssignmentCreatedEvent.class);

            log.info("Parsed assignment.created event: {}", event);

            if (assignmentSnapshotRepository.existsById(event.getAssignmentId())) {
                log.warn("AssignmentSnapshot already exists for assignmentId={}", event.getAssignmentId());
                return;
            }

            AssignmentSnapshot snapshot = new AssignmentSnapshot();
            snapshot.setAssignmentId(event.getAssignmentId());
            snapshot.setCourseId(event.getCourseId());
            snapshot.setTitle(event.getTitle());
            snapshot.setType(event.getType());
            snapshot.setDueDate(event.getDueDate());
            snapshot.setCreatedBy(event.getCreatedBy());
            snapshot.setCreatedAt(event.getCreatedAt());

            assignmentSnapshotRepository.save(snapshot);

            log.info("AssignmentSnapshot saved successfully for assignmentId={}", event.getAssignmentId());

        } catch (Exception e) {
            log.error("Error while consuming assignment.created message: {}", message, e);
        }
    }

    @KafkaListener(topics = "assignment.updated", groupId = "submission-group-v6")
    public void consumeAssignmentUpdated(String message) {

        try {
            log.info("Raw assignment.updated message: {}", message);

            AssignmentUpdatedEvent event =
                    objectMapper.readValue(message, AssignmentUpdatedEvent.class);

            log.info("Parsed assignment.updated event: {}", event);

            AssignmentSnapshot snapshot = assignmentSnapshotRepository
                    .findById(event.getAssignmentId())
                    .orElse(null);

            if (snapshot == null) {
                log.warn("AssignmentSnapshot not found for assignmentId={}", event.getAssignmentId());
                return;
            }

            assignmentSnapshotRepository.save(snapshot);

            log.info("AssignmentSnapshot updated successfully for assignmentId={}", event.getAssignmentId());

        } catch (Exception e) {
            log.error("Error while consuming assignment.updated message: {}", message, e);
        }
    }
}
