package com.school.assignmentservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.assignmentservice.dto.CreateAssignmentRequest;
import com.school.assignmentservice.dto.UpdateAssignmentRequest;
import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.McqQuestionRepository;
import com.school.assignmentservice.service.AssignmentService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AssignmentController.class)
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssignmentService assignmentService;

    @MockBean
    private AssignmentRepository assignmentRepository;

    @MockBean
    private McqQuestionRepository mcqQuestionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @WithMockUser
    @Test
    void createAssignment_shouldReturnCreatedAssignment() throws Exception {

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Java Assignment");
        request.setDescription("OOP");
        request.setType("TEXT");
        request.setDueDate(new Date());

        AssignmentEntity assignment = new AssignmentEntity();
        assignment.setId(1L);
        assignment.setTitle("Java Assignment");

        Mockito.when(assignmentService.createAssignment(any(CreateAssignmentRequest.class), eq(10L)))
                .thenReturn(assignment);

        mockMvc.perform(post("/assignments/teacher/create")
                        .with(csrf())
                        .header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Assignment"));
    }

    @WithMockUser
    @Test
    void getMyAssignmentIds_shouldReturnIds() throws Exception {

        Mockito.when(assignmentRepository.findIdsByTeacherId(10L))
                .thenReturn(List.of(1L, 2L, 3L));

        mockMvc.perform(get("/assignments/teacher/my-ids")
                        .header("X-User-Id", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(1))
                .andExpect(jsonPath("$[1]").value(2))
                .andExpect(jsonPath("$[2]").value(3));
    }

    @WithMockUser
    @Test
    void getAssignmentById_shouldReturnAssignment() throws Exception {

        AssignmentEntity assignment = new AssignmentEntity();
        assignment.setId(1L);
        assignment.setTitle("Test Assignment");

        Mockito.when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        mockMvc.perform(get("/assignments/teacher/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Assignment"));
    }

    @WithMockUser
    @Test
    void updateAssignment_shouldReturnUpdatedAssignment() throws Exception {

        UpdateAssignmentRequest request = new UpdateAssignmentRequest();
        request.setTitle("Updated Title");

        AssignmentEntity updated = new AssignmentEntity();
        updated.setId(1L);
        updated.setTitle("Updated Title");

        Mockito.when(assignmentService.updateAssignment(eq(1L), eq(10L), any(UpdateAssignmentRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/assignments/teacher/1")
                        .with(csrf())
                        .header("X-User-Id", 10)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @WithMockUser
    @Test
    void deleteAssignment_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/assignments/teacher/1")
                        .with(csrf())
                        .header("X-User-Id", 10))
                .andExpect(status().isOk())
                .andExpect(content().string("Assignment deleted successfully"));

        Mockito.verify(assignmentService, times(1)).deleteAssignment(1L, 10L);
    }
}
