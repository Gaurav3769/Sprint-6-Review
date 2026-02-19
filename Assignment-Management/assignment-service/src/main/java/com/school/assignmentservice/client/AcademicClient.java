package com.school.assignmentservice.client;

import com.school.assignmentservice.dto.SectionEntityDto;
import com.school.assignmentservice.dto.SectionEntityDto;
import com.school.assignmentservice.dto.StudentProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AcademicClient {

    private final WebClient webClient;

    public Mono<List<Long>> getSectionIdsByClass(Long classId) {

        return webClient.get()
                .uri("http://localhost:8082/academic/teacher/sections/by-class/" + classId)
                .retrieve()
                .bodyToFlux(SectionEntityDto.class)
                .map(SectionEntityDto::getId)
                .collectList();
    }
    public Mono<StudentProfileResponse> getStudentProfile(Long studentId) {
        return webClient.get()
                .uri("http://localhost:8082/academic/student/" + studentId + "/profile")
                .retrieve()
                .bodyToMono(StudentProfileResponse.class);
    }
}


