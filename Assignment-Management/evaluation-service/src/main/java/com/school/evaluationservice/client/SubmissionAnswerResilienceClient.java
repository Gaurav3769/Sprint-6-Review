package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.McqAnswerDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionAnswerResilienceClient {

    private final SubmissionAnswerClient submissionAnswerClient;

    @CircuitBreaker(name = "submissionService", fallbackMethod = "fallbackMcqAnswers")
    @Retry(name = "submissionService")
    @TimeLimiter(name = "submissionService")
    public CompletableFuture<List<McqAnswerDto>> getMcqAnswers(Long submissionId) {
        return submissionAnswerClient.getMcqAnswers(submissionId).toFuture();
    }

    public CompletableFuture<List<McqAnswerDto>> fallbackMcqAnswers(Long submissionId, Throwable ex) {
        log.error("Fallback triggered: submission-service DOWN while fetching MCQ answers for submissionId={}",
                submissionId, ex);

        return CompletableFuture.completedFuture(List.of());
    }
}
