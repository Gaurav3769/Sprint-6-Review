package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.SubmissionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class SubmissionClient {

    private final WebClient webClient;

    public Mono<SubmissionDto> getSubmission(Long submissionId) {
        return webClient.get()
                .uri("http://localhost:8084/submissions/teacher/" + submissionId)
                .retrieve()
                .bodyToMono(SubmissionDto.class);
    }

}
