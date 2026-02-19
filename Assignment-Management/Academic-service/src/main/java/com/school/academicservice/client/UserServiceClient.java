package com.school.academicservice.client;

import com.school.academicservice.dto.UserResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class UserServiceClient {

    private final WebClient webClient;

    public UserServiceClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<String> getUserRole(Long userId) {
        return webClient.get()
                .uri("http://localhost:8081/users/" + userId + "/role")
                .retrieve()
                .bodyToMono(String.class);
    }
    public List<UserResponse> getAllStudents() {
        return webClient
                .get()
                .uri("http://localhost:8081/users/students") // change port if needed
                .retrieve()
                .bodyToFlux(UserResponse.class)
                .collectList()
                .block();
    }
}
