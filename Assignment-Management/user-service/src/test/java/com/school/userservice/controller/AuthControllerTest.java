package com.school.userservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.userservice.dto.LoginRequest;
import com.school.userservice.dto.LoginResponse;
import com.school.userservice.dto.RegisterRequest;
import com.school.userservice.entity.Role;
import com.school.userservice.entity.User;
import com.school.userservice.service.UserService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @WithMockUser
    @Test
    void register_shouldReturnCreatedUser() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Gaurav");
        request.setEmail("gaurav@gmail.com");
        request.setPassword("12345");

        User user = User.builder()
                .id(1L)
                .name("Gaurav")
                .email("gaurav@gmail.com")
                .role(Role.STUDENT)
                .build();

        Mockito.when(userService.register(any(RegisterRequest.class)))
                .thenReturn(user);

        mockMvc.perform(post("/auth/register")
                        .with(csrf()) // IMPORTANT
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Gaurav"))
                .andExpect(jsonPath("$.email").value("gaurav@gmail.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @WithMockUser
    @Test
    void login_shouldReturnTokenAndRole() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("gaurav@gmail.com");
        request.setPassword("12345");

        LoginResponse response = new LoginResponse("jwt-token-123", "STUDENT");

        Mockito.when(userService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .with(csrf()) // IMPORTANT
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-123"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @WithMockUser
    @Test
    void getUserRole_shouldReturnRole() throws Exception {

        Mockito.when(userService.getRoleById(5L))
                .thenReturn("STUDENT");

        mockMvc.perform(get("/auth/users/5/role"))
                .andExpect(status().isOk())
                .andExpect(content().string("STUDENT"));
    }
}
