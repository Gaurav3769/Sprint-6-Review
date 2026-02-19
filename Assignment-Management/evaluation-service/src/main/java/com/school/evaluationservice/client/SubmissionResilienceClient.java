package com.school.evaluationservice.client;

import com.school.evaluationservice.dto.SubmissionDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionResilienceClient {

    private final SubmissionClient submissionClient;

    @CircuitBreaker(name = "submissionService", fallbackMethod = "fallbackGetSubmission")
    @Retry(name = "submissionService")
    @TimeLimiter(name = "submissionService")
    public CompletableFuture<SubmissionDto> getSubmission(Long submissionId) {
        return submissionClient.getSubmission(submissionId).toFuture();
    }

    public CompletableFuture<SubmissionDto> fallbackGetSubmission(Long submissionId, Throwable ex) {
        log.error("Fallback triggered: submission-service DOWN for getSubmission submissionId={}", submissionId, ex);
        return CompletableFuture.completedFuture(null);
    }
}
