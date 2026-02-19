package com.school.academicservice.controller;

import com.school.academicservice.dto.*;
import com.school.academicservice.entity.*;
import com.school.academicservice.repository.*;
import com.school.academicservice.service.AcademicAdminService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/academic/teacher")
@RequiredArgsConstructor
public class TeacherAcademicController {

    private final AcademicAdminService adminService;

    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final BatchRepository batchRepository;
    private final HouseRepository houseRepository;
    private final StudentAcademicRepository studentAcademicRepository;


    @PostMapping("/class")
    public ClassEntity createClass(@RequestBody CreateClassRequest request) {
        return adminService.createClass(request);
    }

    @PostMapping("/section")
    public SectionEntity createSection(@RequestBody CreateSectionRequest request) {
        return adminService.createSection(request);
    }

    @PostMapping("/house")
    public HouseEntity createHouse(@RequestBody CreateHouseRequest request) {
        return adminService.createHouse(request);
    }

    @PostMapping("/batch")
    public BatchEntity createBatch(@RequestBody CreateBatchRequest request) {
        return adminService.createBatch(request);
    }

    @GetMapping("/classes")
    public List<ClassEntity> getAllClasses() {
        return classRepository.findAll();
    }

    @GetMapping("/sections")
    public List<SectionEntity> getAllSections() {
        return sectionRepository.findAll();
    }

    @GetMapping("/batches")
    public List<BatchEntity> getAllBatches() {
        return batchRepository.findAll();
    }

    @GetMapping("/houses")
    public List<HouseEntity> getAllHouses() {
        return houseRepository.findAll();
    }

    @GetMapping("/sections/by-class/{classId}")
    public List<SectionEntity> getSectionsByClass(@PathVariable Long classId) {
        ClassEntity cls = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        return sectionRepository.findByClassEntity(cls);
    }

    @GetMapping("/batches/by-section/{sectionId}")
    public List<StudentAcademicEntity> getBatchesBySection(@PathVariable Long sectionId) {
        SectionEntity section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        return studentAcademicRepository.findBySectionEntity(section);
    }

    @Transactional
    @PostMapping("/profile")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentAcademicEntity assignStudentProfile(@RequestBody AssignStudentProfileRequest request) {
        return adminService.assignStudentProfile(request);
    }

    @DeleteMapping("/student/profile/{studentId}")
    public String deleteStudentProfile(@PathVariable Long studentId) {
        adminService.deleteProfile(studentId);
        return "Student profile deleted successfully";
    }


    @PostMapping("/batch/student")
    public String addStudentToBatch(@RequestBody AddStudentToBatchRequest request,
                                    @RequestHeader("X-User-Role") String role) {
        adminService.addStudentToBatch(request);
        return "Student added to batch successfully";
    }

    @PutMapping("/batch/{batchId}")
    public BatchEntity updateBatch(@PathVariable Long batchId,
                                   @RequestBody UpdateBatchRequest request) {
        return adminService.updateBatch(batchId, request);
    }

    @DeleteMapping("/batch/{batchId}")
    public String deleteBatch(@PathVariable Long batchId) {
        adminService.deleteBatch(batchId);
        return "Batch deleted successfully";
    }

    @DeleteMapping("/batch/{batchId}/student/{studentId}")
    public String removeStudentFromBatch(@PathVariable Long batchId,
                                         @PathVariable Long studentId) {
        adminService.removeStudentFromBatch(batchId, studentId);
        return "Student removed from batch successfully";
    }
}
