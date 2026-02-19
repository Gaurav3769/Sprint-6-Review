package com.school.submissionservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.submissionservice.dto.McqSubmissionRequest;
import com.school.submissionservice.dto.TextSubmissionRequest;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.repository.SubmissionRepository;
import com.school.submissionservice.service.SubmissionService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentSubmissionController.class)
class StudentSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubmissionService submissionService;

    @MockBean
    private SubmissionRepository submissionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @WithMockUser
    @Test
    void submitText_shouldReturnSubmission() throws Exception {

        TextSubmissionRequest request = new TextSubmissionRequest();
        request.setAssignmentId(1L);
        request.setTextAnswer("My Answer");

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(10L);
        saved.setSubmissionType("TEXT");

        Mockito.when(submissionService.submitText(any(TextSubmissionRequest.class), eq(101L)))
                .thenReturn(saved);

        mockMvc.perform(post("/submissions/student/submit/text")
                        .with(csrf())
                        .header("X-User-Id", 101)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.submissionType").value("TEXT"));
    }

    @WithMockUser
    @Test
    void submitMcq_shouldReturnSubmission() throws Exception {

        McqSubmissionRequest request = new McqSubmissionRequest();
        request.setAssignmentId(1L);

        SubmissionEntity saved = new SubmissionEntity();
        saved.setId(20L);
        saved.setSubmissionType("MCQ");

        Mockito.when(submissionService.submitMcq(any(McqSubmissionRequest.class), eq(101L)))
                .thenReturn(saved);

        mockMvc.perform(post("/submissions/student/submit/mcq")
                        .with(csrf())
                        .header("X-User-Id", 101)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.submissionType").value("MCQ"));
    }

    @WithMockUser
    @Test
    void mySubmissionForAssignment_shouldReturnSubmission() throws Exception {

        SubmissionEntity s1 = new SubmissionEntity();
        s1.setId(1L);
        s1.setAssignmentId(10L);

        Mockito.when(submissionRepository.findByAssignmentIdAndStudentId(10L, 101L))
                .thenReturn(Optional.of(s1));

        mockMvc.perform(get("/submissions/student/assignment/10")
                        .header("X-User-Id", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.assignmentId").value(10));
    }
}
