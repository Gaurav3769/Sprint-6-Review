package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.AssignmentDto;
import com.school.evaluationservice.dto.McqQuestionDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentResilienceClient {

    private final AssignmentClient assignmentClient;
    private final WebClient webClient;

    @CircuitBreaker(name = "assignmentService", fallbackMethod = "fallbackMcqQuestions")
    @Retry(name = "assignmentService")
    @TimeLimiter(name = "assignmentService")
    public CompletableFuture<List<McqQuestionDto>> getMcqQuestions(Long assignmentId) {
        return assignmentClient.getMcqQuestions(assignmentId).toFuture();
    }

    @CircuitBreaker(name = "assignmentService", fallbackMethod = "fallbackAssignment")
    @Retry(name = "assignmentService")
    @TimeLimiter(name = "assignmentService")
    public CompletableFuture<AssignmentDto> getAssignment(Long assignmentId) {
        return webClient.get()
                .uri("/assignments/internal/" + assignmentId)
                .retrieve()
                .bodyToMono(AssignmentDto.class)
                .toFuture();
    }

    public CompletableFuture<List<McqQuestionDto>> fallbackMcqQuestions(Long assignmentId, Throwable ex) {
        log.error("Fallback: assignment-service DOWN for assignmentId={}", assignmentId, ex);
        return CompletableFuture.completedFuture(List.of());
    }

    public CompletableFuture<AssignmentDto> fallbackAssignment(Long assignmentId, Throwable ex) {
        log.error("Fallback: assignment-service DOWN for getAssignment assignmentId={}", assignmentId, ex);
        return CompletableFuture.completedFuture(null);
    }
}
