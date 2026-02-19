package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.McqQuestionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AssignmentClient {

    private final WebClient webClient;

    public Mono<List<McqQuestionDto>> getMcqQuestions(Long assignmentId) {
        return webClient.get()
                .uri("/assignments/internal/" + assignmentId + "/mcqs")
                .retrieve()
                .bodyToFlux(McqQuestionDto.class)
                .collectList();
    }
}

