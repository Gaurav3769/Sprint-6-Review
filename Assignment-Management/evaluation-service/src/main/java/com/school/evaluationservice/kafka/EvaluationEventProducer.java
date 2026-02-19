package com.school.evaluationservice.kafka;

import com.school.evaluationservice.event.EvaluationCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EvaluationEventProducer {


    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishEvaluationCompleted(EvaluationCompletedEvent event) {
        kafkaTemplate.send(KafkaTopics.EVALUATION_COMPLETED, event);
    }
}
