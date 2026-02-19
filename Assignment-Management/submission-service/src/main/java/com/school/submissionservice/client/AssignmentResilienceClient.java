package com.school.submissionservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentResilienceClient {

    private final AssignmentClient assignmentClient;

    @CircuitBreaker(name = "assignmentService", fallbackMethod = "fallbackDueDate")
    @Retry(name = "assignmentService")
    @TimeLimiter(name = "assignmentService")
    public CompletableFuture<Date> getDueDate(Long assignmentId) {
        return assignmentClient.getDueDate(assignmentId).toFuture();
    }

    public CompletableFuture<Date> fallbackDueDate(Long assignmentId, Throwable ex) {
        log.error("Fallback triggered: assignment-service DOWN for getDueDate assignmentId={}", assignmentId, ex);
        return CompletableFuture.completedFuture(null);
    }

    @CircuitBreaker(name = "assignmentService", fallbackMethod = "fallbackAssignmentIds")
    @Retry(name = "assignmentService")
    @TimeLimiter(name = "assignmentService")
    public CompletableFuture<List<Long>> getAssignmentIdsByTeacher(Long teacherId) {
        return assignmentClient.getAssignmentIdsByTeacher(teacherId).toFuture();
    }

    public CompletableFuture<List<Long>> fallbackAssignmentIds(Long teacherId, Throwable ex) {
        log.error("Fallback triggered: assignment-service DOWN for teacherId={}", teacherId, ex);
        return CompletableFuture.completedFuture(List.of());
    }
}
