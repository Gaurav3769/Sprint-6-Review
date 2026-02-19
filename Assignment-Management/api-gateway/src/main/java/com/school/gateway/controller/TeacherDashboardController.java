package com.school.gateway.controller;

import com.school.gateway.dto.TeacherDashboardStatsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@CrossOrigin(origins = "http://localhost:5173")

@RestController
@RequestMapping("/dashboard/teacher")
@RequiredArgsConstructor
public class TeacherDashboardController {

    private final WebClient.Builder webClientBuilder;

    @GetMapping("/stats")
    public Mono<TeacherDashboardStatsResponse> getStats(
            @RequestHeader("X-User-Id") Long teacherId
    ) {

        Mono<Long> totalAssignments = webClientBuilder.build()
                .get()
                .uri("http://localhost:8083/assignments/teacher/my-ids")
                .header("X-User-Id", teacherId.toString())
                .retrieve()
                .bodyToFlux(Long.class)
                .count();


        Mono<Long> totalSubmissions = webClientBuilder.build()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("localhost")
                        .port(8084)
                        .path("/submissions/teacher/my/filter")
                        .queryParam("status", "SUBMITTED")
                        .build())
                .header("X-User-Id", teacherId.toString())
                .retrieve()
                .bodyToFlux(Object.class)
                .count();



        return Mono.zip(totalAssignments, totalSubmissions)
                .map(tuple -> new TeacherDashboardStatsResponse(
                        tuple.getT1(),
                        tuple.getT2()
                ));
    }
}
