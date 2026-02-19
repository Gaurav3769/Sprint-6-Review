package com.school.submissionservice.client;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor

public class AssignmentClient {

    private final WebClient webClient;

    public Mono<List<Long>> getAssignmentIdsByTeacher(Long teacherId) {

        return webClient.get()
                .uri("http://localhost:8083/assignments/teacher/my-ids")
                .header("X-User-Id", teacherId.toString())
                .retrieve()
                .bodyToFlux(Long.class)
                .collectList();
    }

    public Mono<Date> getDueDate(Long assignmentId) {
        return webClient.get()
                .uri("http://localhost:8083/assignments/teacher/" + assignmentId + "/due-date")
                .retrieve()
                .bodyToMono(Date.class);
    }

}
