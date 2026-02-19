package com.school.submissionservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic assignmentCreatedTopic() {
        return new NewTopic("assignment.created", 3, (short) 1);
    }

    @Bean
    public NewTopic assignmentUpdatedTopic() {
        return new NewTopic("assignment.updated", 3, (short) 1);
    }

    @Bean
    public NewTopic submissionCreatedTopic() {
        return new NewTopic("submission.created", 3, (short) 1);
    }

    @Bean
    public NewTopic evaluationCompletedTopic() {
        return new NewTopic("evaluation.completed", 3, (short) 1);
    }
}
