package com.school.academicservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.academicservice.dto.*;
import com.school.academicservice.entity.BatchEntity;
import com.school.academicservice.entity.ClassEntity;
import com.school.academicservice.entity.HouseEntity;
import com.school.academicservice.entity.SectionEntity;
import com.school.academicservice.entity.StudentAcademicEntity;
import com.school.academicservice.repository.*;
import com.school.academicservice.service.AcademicAdminService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeacherAcademicController.class)
class TeacherAcademicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AcademicAdminService adminService;

    @MockBean
    private ClassRepository classRepository;

    @MockBean
    private SectionRepository sectionRepository;

    @MockBean
    private BatchRepository batchRepository;

    @MockBean
    private HouseRepository houseRepository;

    @MockBean
    private StudentAcademicRepository studentAcademicRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------------- CREATE CLASS ----------------

    @WithMockUser
    @Test
    void createClass_shouldReturnCreatedClass() throws Exception {

        CreateClassRequest request = new CreateClassRequest();
        request.setName("DAC");
        request.setAcademicYear("2025");

        ClassEntity cls = new ClassEntity();
        cls.setId(1L);
        cls.setName("DAC");
        cls.setAcademicYear("2025");

        Mockito.when(adminService.createClass(any(CreateClassRequest.class)))
                .thenReturn(cls);

        mockMvc.perform(post("/academic/teacher/class")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("DAC"))
                .andExpect(jsonPath("$.academicYear").value("2025"));
    }

    // ---------------- CREATE SECTION ----------------

    @WithMockUser
    @Test
    void createSection_shouldReturnCreatedSection() throws Exception {

        CreateSectionRequest request = new CreateSectionRequest();
        request.setName("A");
        request.setClassId(1L);

        SectionEntity section = new SectionEntity();
        section.setId(1L);
        section.setName("A");

        Mockito.when(adminService.createSection(any(CreateSectionRequest.class)))
                .thenReturn(section);

        mockMvc.perform(post("/academic/teacher/section")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("A"));
    }

    // ---------------- CREATE HOUSE ----------------

    @WithMockUser
    @Test
    void createHouse_shouldReturnCreatedHouse() throws Exception {

        CreateHouseRequest request = new CreateHouseRequest();
        request.setName("Red");

        HouseEntity house = new HouseEntity();
        house.setId(1L);
        house.setName("Red");

        Mockito.when(adminService.createHouse(any(CreateHouseRequest.class)))
                .thenReturn(house);

        mockMvc.perform(post("/academic/teacher/house")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Red"));
    }

    // ---------------- CREATE BATCH ----------------

    @WithMockUser
    @Test
    void createBatch_shouldReturnCreatedBatch() throws Exception {

        CreateBatchRequest request = new CreateBatchRequest();
        request.setName("Batch-1");
        request.setDescription("Morning Batch");

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);
        batch.setName("Batch-1");
        batch.setDescription("Morning Batch");

        Mockito.when(adminService.createBatch(any(CreateBatchRequest.class)))
                .thenReturn(batch);

        mockMvc.perform(post("/academic/teacher/batch")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Batch-1"))
                .andExpect(jsonPath("$.description").value("Morning Batch"));
    }

    // ---------------- GET ALL CLASSES ----------------

    @WithMockUser
    @Test
    void getAllClasses_shouldReturnList() throws Exception {

        ClassEntity cls = new ClassEntity();
        cls.setId(1L);
        cls.setName("DAC");
        cls.setAcademicYear("2025");

        Mockito.when(classRepository.findAll()).thenReturn(List.of(cls));

        mockMvc.perform(get("/academic/teacher/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("DAC"));
    }

    // ---------------- GET ALL SECTIONS ----------------

    @WithMockUser
    @Test
    void getAllSections_shouldReturnList() throws Exception {

        SectionEntity section = new SectionEntity();
        section.setId(1L);
        section.setName("A");

        Mockito.when(sectionRepository.findAll()).thenReturn(List.of(section));

        mockMvc.perform(get("/academic/teacher/sections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("A"));
    }

    // ---------------- GET ALL BATCHES ----------------

    @WithMockUser
    @Test
    void getAllBatches_shouldReturnList() throws Exception {

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);
        batch.setName("Batch-1");

        Mockito.when(batchRepository.findAll()).thenReturn(List.of(batch));

        mockMvc.perform(get("/academic/teacher/batches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Batch-1"));
    }

    // ---------------- GET ALL HOUSES ----------------

    @WithMockUser
    @Test
    void getAllHouses_shouldReturnList() throws Exception {

        HouseEntity house = new HouseEntity();
        house.setId(1L);
        house.setName("Red");

        Mockito.when(houseRepository.findAll()).thenReturn(List.of(house));

        mockMvc.perform(get("/academic/teacher/houses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Red"));
    }

    // ---------------- ASSIGN STUDENT PROFILE ----------------

    @WithMockUser
    @Test
    void assignStudentProfile_shouldReturnCreatedProfile() throws Exception {

        AssignStudentProfileRequest request = new AssignStudentProfileRequest();
        request.setStudentId(101L);
        request.setClassId(1L);
        request.setSectionId(2L);
        request.setHouseId(3L);
        request.setBatchIds(List.of(10L));

        StudentAcademicEntity profile = new StudentAcademicEntity();
        profile.setId(1L);
        profile.setStudentId(101L);

        Mockito.when(adminService.assignStudentProfile(any(AssignStudentProfileRequest.class)))
                .thenReturn(profile);

        mockMvc.perform(post("/academic/teacher/profile")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.studentId").value(101));
    }

    // ---------------- DELETE STUDENT PROFILE ----------------

    @WithMockUser
    @Test
    void deleteStudentProfile_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/academic/teacher/student/profile/101")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Student profile deleted successfully"));

        Mockito.verify(adminService, times(1)).deleteProfile(101L);
    }

    // ---------------- ADD STUDENT TO BATCH ----------------

    @WithMockUser
    @Test
    void addStudentToBatch_shouldReturnSuccessMessage() throws Exception {

        AddStudentToBatchRequest request = new AddStudentToBatchRequest();
        request.setBatchId(1L);
        request.setStudentId(101L);

        mockMvc.perform(post("/academic/teacher/batch/student")
                        .with(csrf())
                        .header("X-User-Role", "TEACHER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Student added to batch successfully"));

        Mockito.verify(adminService, times(1)).addStudentToBatch(any(AddStudentToBatchRequest.class));
    }

    // ---------------- UPDATE BATCH ----------------

    @WithMockUser
    @Test
    void updateBatch_shouldReturnUpdatedBatch() throws Exception {

        UpdateBatchRequest request = new UpdateBatchRequest();
        request.setBatchName("Updated Batch");
        request.setDescription("Updated Desc");

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);
        batch.setName("Updated Batch");
        batch.setDescription("Updated Desc");

        Mockito.when(adminService.updateBatch(eq(1L), any(UpdateBatchRequest.class)))
                .thenReturn(batch);

        mockMvc.perform(put("/academic/teacher/batch/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Batch"))
                .andExpect(jsonPath("$.description").value("Updated Desc"));
    }

    // ---------------- DELETE BATCH ----------------

    @WithMockUser
    @Test
    void deleteBatch_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/academic/teacher/batch/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Batch deleted successfully"));

        Mockito.verify(adminService, times(1)).deleteBatch(1L);
    }

    // ---------------- REMOVE STUDENT FROM BATCH ----------------

    @WithMockUser
    @Test
    void removeStudentFromBatch_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/academic/teacher/batch/1/student/101")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Student removed from batch successfully"));

        Mockito.verify(adminService, times(1)).removeStudentFromBatch(1L, 101L);
    }
}
