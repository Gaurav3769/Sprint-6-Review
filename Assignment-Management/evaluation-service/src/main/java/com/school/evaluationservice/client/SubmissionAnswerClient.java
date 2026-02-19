package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.McqAnswerDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SubmissionAnswerClient {

    private final WebClient webClient;

    public Mono<List<McqAnswerDto>> getMcqAnswers(Long submissionId) {
        return webClient.get()
                .uri("http://localhost:8084/submissions/internal/" + submissionId + "/mcq-answers")
                .retrieve()
                .bodyToFlux(McqAnswerDto.class)
                .collectList();
    }
}
