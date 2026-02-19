package com.school.academicservice.service;

import com.school.academicservice.client.UserServiceClient;
import com.school.academicservice.dto.*;
import com.school.academicservice.entity.*;
import com.school.academicservice.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicAdminServiceTest {

    @Mock
    private ClassRepository classRepository;

    @Mock
    private SectionRepository sectionRepository;

    @Mock
    private HouseRepository houseRepository;

    @Mock
    private BatchRepository batchRepository;

    @Mock
    private StudentAcademicRepository studentAcademicRepository;

    @Mock
    private BatchStudentRepository batchStudentRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private AcademicAdminService academicAdminService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- CREATE CLASS ----------------

    @Test
    void createClass_shouldCreateSuccessfully() {

        CreateClassRequest request = new CreateClassRequest();
        request.setName("DAC");
        request.setAcademicYear("2025");

        when(classRepository.findByNameAndAcademicYear("DAC", "2025"))
                .thenReturn(Optional.empty());

        ClassEntity saved = new ClassEntity();
        saved.setId(1L);
        saved.setName("DAC");
        saved.setAcademicYear("2025");

        when(classRepository.save(any(ClassEntity.class))).thenReturn(saved);

        ClassEntity result = academicAdminService.createClass(request);

        assertNotNull(result);
        assertEquals("DAC", result.getName());
        assertEquals("2025", result.getAcademicYear());

        verify(classRepository, times(1)).save(any(ClassEntity.class));
    }

    @Test
    void createClass_shouldThrowIfAlreadyExists() {

        CreateClassRequest request = new CreateClassRequest();
        request.setName("DAC");
        request.setAcademicYear("2025");

        ClassEntity existing = new ClassEntity();
        existing.setId(1L);

        when(classRepository.findByNameAndAcademicYear("DAC", "2025"))
                .thenReturn(Optional.of(existing));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.createClass(request));

        assertEquals("Class already exists", ex.getMessage());
    }

    // ---------------- CREATE SECTION ----------------

    @Test
    void createSection_shouldCreateSuccessfully() {

        CreateSectionRequest request = new CreateSectionRequest();
        request.setName("A");
        request.setClassId(1L);

        ClassEntity cls = new ClassEntity();
        cls.setId(1L);
        cls.setName("DAC");

        when(classRepository.findById(1L)).thenReturn(Optional.of(cls));
        when(sectionRepository.findByNameAndClassEntity("A", cls)).thenReturn(Optional.empty());

        SectionEntity saved = new SectionEntity();
        saved.setId(10L);
        saved.setName("A");
        saved.setClassEntity(cls);

        when(sectionRepository.save(any(SectionEntity.class))).thenReturn(saved);

        SectionEntity result = academicAdminService.createSection(request);

        assertNotNull(result);
        assertEquals("A", result.getName());
        assertEquals(1L, result.getClassEntity().getId());
    }

    @Test
    void createSection_shouldThrowIfClassNotFound() {

        CreateSectionRequest request = new CreateSectionRequest();
        request.setName("A");
        request.setClassId(1L);

        when(classRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.createSection(request));

        assertEquals("Class not found", ex.getMessage());
    }

    // ---------------- CREATE HOUSE ----------------

    @Test
    void createHouse_shouldCreateSuccessfully() {

        CreateHouseRequest request = new CreateHouseRequest();
        request.setName("Red");

        when(houseRepository.findByName("Red")).thenReturn(Optional.empty());

        HouseEntity saved = new HouseEntity();
        saved.setId(1L);
        saved.setName("Red");

        when(houseRepository.save(any(HouseEntity.class))).thenReturn(saved);

        HouseEntity result = academicAdminService.createHouse(request);

        assertNotNull(result);
        assertEquals("Red", result.getName());
    }

    @Test
    void createHouse_shouldThrowIfHouseExists() {

        CreateHouseRequest request = new CreateHouseRequest();
        request.setName("Red");

        when(houseRepository.findByName("Red"))
                .thenReturn(Optional.of(new HouseEntity()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.createHouse(request));

        assertEquals("House already exists", ex.getMessage());
    }

    // ---------------- CREATE BATCH ----------------

    @Test
    void createBatch_shouldCreateSuccessfully() {

        CreateBatchRequest request = new CreateBatchRequest();
        request.setName("Batch-1");
        request.setDescription("Morning Batch");

        when(batchRepository.findByName("Batch-1")).thenReturn(Optional.empty());

        BatchEntity saved = new BatchEntity();
        saved.setId(1L);
        saved.setName("Batch-1");
        saved.setDescription("Morning Batch");

        when(batchRepository.save(any(BatchEntity.class))).thenReturn(saved);

        BatchEntity result = academicAdminService.createBatch(request);

        assertNotNull(result);
        assertEquals("Batch-1", result.getName());
    }

    @Test
    void createBatch_shouldThrowIfBatchExists() {

        CreateBatchRequest request = new CreateBatchRequest();
        request.setName("Batch-1");

        when(batchRepository.findByName("Batch-1"))
                .thenReturn(Optional.of(new BatchEntity()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.createBatch(request));

        assertEquals("Batch already exists", ex.getMessage());
    }

    // ---------------- ADD STUDENT TO BATCH ----------------

    @Test
    void addStudentToBatch_shouldAddSuccessfully() {

        AddStudentToBatchRequest request = new AddStudentToBatchRequest();
        request.setBatchId(1L);
        request.setStudentId(100L);

        when(userServiceClient.getUserRole(100L)).thenReturn(Mono.just("STUDENT"));

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);

        when(batchRepository.findById(1L)).thenReturn(Optional.of(batch));
        when(batchStudentRepository.existsByBatchEntity_IdAndStudentId(1L, 100L))
                .thenReturn(false);

        academicAdminService.addStudentToBatch(request);

        verify(batchStudentRepository, times(1)).save(any(BatchStudentEntity.class));
    }

    @Test
    void addStudentToBatch_shouldThrowIfTeacherAdded() {

        AddStudentToBatchRequest request = new AddStudentToBatchRequest();
        request.setBatchId(1L);
        request.setStudentId(200L);

        when(userServiceClient.getUserRole(200L)).thenReturn(Mono.just("TEACHER"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.addStudentToBatch(request));

        assertEquals("You cannot add a teacher to a batch", ex.getMessage());
    }

    @Test
    void addStudentToBatch_shouldThrowIfStudentAlreadyInBatch() {

        AddStudentToBatchRequest request = new AddStudentToBatchRequest();
        request.setBatchId(1L);
        request.setStudentId(100L);

        when(userServiceClient.getUserRole(100L)).thenReturn(Mono.just("STUDENT"));

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);

        when(batchRepository.findById(1L)).thenReturn(Optional.of(batch));

        when(batchStudentRepository.existsByBatchEntity_IdAndStudentId(1L, 100L))
                .thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.addStudentToBatch(request));

        assertEquals("Student already in batch", ex.getMessage());
    }

    // ---------------- ASSIGN STUDENT PROFILE ----------------

    @Test
    void assignStudentProfile_shouldAssignSuccessfully() {

        AssignStudentProfileRequest request = new AssignStudentProfileRequest();
        request.setStudentId(101L);
        request.setClassId(1L);
        request.setSectionId(2L);
        request.setHouseId(3L);
        request.setBatchIds(java.util.List.of(10L, 20L));

        // Existing academic profile not found
        when(studentAcademicRepository.findByStudentId(101L))
                .thenReturn(Optional.empty());

        ClassEntity cls = new ClassEntity();
        cls.setId(1L);

        SectionEntity section = new SectionEntity();
        section.setId(2L);

        HouseEntity house = new HouseEntity();
        house.setId(3L);

        when(classRepository.findById(1L)).thenReturn(Optional.of(cls));
        when(sectionRepository.findById(2L)).thenReturn(Optional.of(section));
        when(houseRepository.findById(3L)).thenReturn(Optional.of(house));

        StudentAcademicEntity savedAcademic = new StudentAcademicEntity();
        savedAcademic.setId(1L);
        savedAcademic.setStudentId(101L);
        savedAcademic.setClassEntity(cls);
        savedAcademic.setSectionEntity(section);
        savedAcademic.setHouseEntity(house);

        when(studentAcademicRepository.save(any(StudentAcademicEntity.class)))
                .thenReturn(savedAcademic);

        BatchEntity batch1 = new BatchEntity();
        batch1.setId(10L);

        BatchEntity batch2 = new BatchEntity();
        batch2.setId(20L);

        when(batchRepository.findById(10L)).thenReturn(Optional.of(batch1));
        when(batchRepository.findById(20L)).thenReturn(Optional.of(batch2));

        StudentAcademicEntity result = academicAdminService.assignStudentProfile(request);

        assertNotNull(result);
        assertEquals(101L, result.getStudentId());
        assertEquals(1L, result.getClassEntity().getId());
        assertEquals(2L, result.getSectionEntity().getId());
        assertEquals(3L, result.getHouseEntity().getId());

        verify(batchStudentRepository, times(1)).deleteByStudentId(101L);
        verify(batchStudentRepository, times(1)).saveAll(anyList());
    }

    @Test
    void assignStudentProfile_shouldThrowIfBatchNotFound() {

        AssignStudentProfileRequest request = new AssignStudentProfileRequest();
        request.setStudentId(101L);
        request.setClassId(1L);
        request.setSectionId(2L);
        request.setHouseId(3L);
        request.setBatchIds(java.util.List.of(99L));

        when(studentAcademicRepository.findByStudentId(101L))
                .thenReturn(Optional.empty());

        when(classRepository.findById(1L)).thenReturn(Optional.of(new ClassEntity()));
        when(sectionRepository.findById(2L)).thenReturn(Optional.of(new SectionEntity()));
        when(houseRepository.findById(3L)).thenReturn(Optional.of(new HouseEntity()));

        when(studentAcademicRepository.save(any(StudentAcademicEntity.class)))
                .thenReturn(new StudentAcademicEntity());

        when(batchRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.assignStudentProfile(request));

        assertTrue(ex.getMessage().contains("Batch not found"));
    }

    // ---------------- UPDATE BATCH ----------------

    @Test
    void updateBatch_shouldUpdateSuccessfully() {

        UpdateBatchRequest request = new UpdateBatchRequest();
        request.setBatchName("Updated Batch");
        request.setDescription("Updated Desc");

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);
        batch.setName("Old Batch");
        batch.setDescription("Old Desc");

        when(batchRepository.findById(1L)).thenReturn(Optional.of(batch));
        when(batchRepository.save(any(BatchEntity.class))).thenReturn(batch);

        BatchEntity updated = academicAdminService.updateBatch(1L, request);

        assertNotNull(updated);
        assertEquals("Updated Batch", updated.getName());
        assertEquals("Updated Desc", updated.getDescription());

        verify(batchRepository, times(1)).save(batch);
    }

    @Test
    void updateBatch_shouldThrowIfBatchNotFound() {

        UpdateBatchRequest request = new UpdateBatchRequest();
        request.setBatchName("Updated Batch");

        when(batchRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.updateBatch(1L, request));

        assertEquals("Batch not found", ex.getMessage());
    }

    // ---------------- DELETE BATCH ----------------

    @Test
    void deleteBatch_shouldDeleteSuccessfully() {

        BatchEntity batch = new BatchEntity();
        batch.setId(1L);

        when(batchRepository.findById(1L)).thenReturn(Optional.of(batch));

        academicAdminService.deleteBatch(1L);

        verify(batchStudentRepository, times(1)).deleteByBatchEntity_Id(1L);
        verify(batchRepository, times(1)).delete(batch);
    }

    @Test
    void deleteBatch_shouldThrowIfBatchNotFound() {

        when(batchRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.deleteBatch(1L));

        assertEquals("Batch not found", ex.getMessage());
    }

    // ---------------- REMOVE STUDENT FROM BATCH ----------------

    @Test
    void removeStudentFromBatch_shouldRemoveSuccessfully() {

        BatchStudentEntity bs = new BatchStudentEntity();
        bs.setId(1L);
        bs.setStudentId(100L);

        when(batchStudentRepository.findByBatchEntity_IdAndStudentId(1L, 100L))
                .thenReturn(Optional.of(bs));

        academicAdminService.removeStudentFromBatch(1L, 100L);

        verify(batchStudentRepository, times(1)).delete(bs);
    }

    @Test
    void removeStudentFromBatch_shouldThrowIfStudentNotFoundInBatch() {

        when(batchStudentRepository.findByBatchEntity_IdAndStudentId(1L, 100L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.removeStudentFromBatch(1L, 100L));

        assertEquals("Student not found in this batch", ex.getMessage());
    }

    // ---------------- DELETE PROFILE ----------------

    @Test
    void deleteProfile_shouldDeleteSuccessfully() {

        StudentAcademicEntity profile = new StudentAcademicEntity();
        profile.setId(1L);
        profile.setStudentId(101L);

        when(studentAcademicRepository.findByStudentId(101L))
                .thenReturn(Optional.of(profile));

        academicAdminService.deleteProfile(101L);

        verify(studentAcademicRepository, times(1)).delete(profile);
    }

    @Test
    void deleteProfile_shouldThrowIfProfileNotFound() {

        when(studentAcademicRepository.findByStudentId(101L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> academicAdminService.deleteProfile(101L));

        assertEquals("Student profile not found", ex.getMessage());
    }
    // ---------------- GET PENDING STUDENTS ----------------

    @Test
    void getPendingStudents_shouldReturnOnlyStudentsWithoutAcademicProfile() {

        UserResponse student1 = new UserResponse();
        student1.setId(1L);
        student1.setName("Gaurav");
        student1.setEmail("gaurav@gmail.com");

        UserResponse student2 = new UserResponse();
        student2.setId(2L);
        student2.setName("Aman");
        student2.setEmail("aman@gmail.com");

        when(userServiceClient.getAllStudents()).thenReturn(List.of(student1, student2));

        // student1 has NO academic profile
        when(studentAcademicRepository.findByStudentId(1L)).thenReturn(Optional.empty());

        // student2 already has academic profile
        when(studentAcademicRepository.findByStudentId(2L))
                .thenReturn(Optional.of(new StudentAcademicEntity()));

        List<PendingStudentResponse> pending = academicAdminService.getPendingStudents();

        assertNotNull(pending);
        assertEquals(1, pending.size());

        assertEquals(1L, pending.get(0).getId());
        assertEquals("Gaurav", pending.get(0).getName());
        assertEquals("gaurav@gmail.com", pending.get(0).getEmail());
    }

    @Test
    void getPendingStudents_shouldReturnEmptyIfAllStudentsHaveProfiles() {

        UserResponse student1 = new UserResponse();
        student1.setId(1L);
        student1.setName("Gaurav");
        student1.setEmail("gaurav@gmail.com");

        when(userServiceClient.getAllStudents()).thenReturn(List.of(student1));

        when(studentAcademicRepository.findByStudentId(1L))
                .thenReturn(Optional.of(new StudentAcademicEntity()));

        List<PendingStudentResponse> pending = academicAdminService.getPendingStudents();

        assertNotNull(pending);
        assertEquals(0, pending.size());
    }

}
