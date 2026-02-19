package com.school.evaluationservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.evaluationservice.dto.*;
import com.school.evaluationservice.entity.EvaluationEntity;
import com.school.evaluationservice.repository.EvaluationRepository;
import com.school.evaluationservice.service.EvaluationService;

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
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EvaluationController.class)
class EvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EvaluationService evaluationService;

    @MockBean
    private EvaluationRepository evaluationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @WithMockUser
    @Test
    void manualEvaluate_shouldReturnEvaluation() throws Exception {

        ManualEvaluationRequest request = new ManualEvaluationRequest();
        request.setSubmissionId(1L);
        request.setMarksObtained(8);
        request.setTotalMarks(10);
        request.setFeedback("Good");

        EvaluationEntity saved = new EvaluationEntity();
        saved.setId(10L);
        saved.setStatus("EVALUATED");

        Mockito.when(evaluationService.manualEvaluate(any(ManualEvaluationRequest.class), eq(500L)))
                .thenReturn(saved);

        mockMvc.perform(post("/evaluations/teacher/manual")
                        .with(csrf())
                        .header("X-User-Id", 500)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("EVALUATED"));
    }

    @WithMockUser
    @Test
    void autoEvaluateMcq_shouldReturnEvaluation() throws Exception {

        AutoMcqEvaluationRequest request = new AutoMcqEvaluationRequest();
        request.setSubmissionId(1L);

        EvaluationEntity saved = new EvaluationEntity();
        saved.setId(20L);
        saved.setStatus("EVALUATED");

        Mockito.when(evaluationService.autoEvaluateMcq(any(AutoMcqEvaluationRequest.class)))
                .thenReturn(saved);

        mockMvc.perform(post("/evaluations/teacher/mcq/auto")
                        .with(csrf())
                        .header("X-User-Id", 500)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.status").value("EVALUATED"));
    }

    @WithMockUser
    @Test
    void myEvaluations_shouldReturnList() throws Exception {

        EvaluationEntity e1 = new EvaluationEntity();
        e1.setId(1L);

        Mockito.when(evaluationRepository.findByStudentId(101L))
                .thenReturn(List.of(e1));

        mockMvc.perform(get("/evaluations/student/my")
                        .header("X-User-Id", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @WithMockUser
    @Test
    void updateEvaluation_shouldReturnUpdatedEvaluation() throws Exception {

        UpdateEvaluationRequest request = new UpdateEvaluationRequest();
        request.setMarksObtained(9);
        request.setTotalMarks(10);
        request.setFeedback("Updated");

        EvaluationEntity updated = new EvaluationEntity();
        updated.setId(1L);

        Mockito.when(evaluationService.updateEvaluation(eq(1L), eq(500L), any(UpdateEvaluationRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/evaluations/teacher/1")
                        .with(csrf())
                        .header("X-User-Id", 500)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @WithMockUser
    @Test
    void deleteEvaluation_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/evaluations/teacher/1")
                        .with(csrf())
                        .header("X-User-Id", 500))
                .andExpect(status().isOk())
                .andExpect(content().string("Evaluation deleted successfully"));

        Mockito.verify(evaluationService, times(1)).deleteEvaluation(1L, 500L);
    }

    @WithMockUser
    @Test
    void getEvaluationBySubmission_shouldReturnEvaluation() throws Exception {

        EvaluationEntity evaluation = new EvaluationEntity();
        evaluation.setId(99L);
        evaluation.setSubmissionId(10L);

        Mockito.when(evaluationRepository.findBySubmissionId(10L))
                .thenReturn(Optional.of(evaluation));

        mockMvc.perform(get("/evaluations/teacher/submission/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.submissionId").value(10));
    }
}
