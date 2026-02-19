package com.school.academicservice.service;

import com.school.academicservice.client.UserServiceClient;
import com.school.academicservice.dto.*;
import com.school.academicservice.entity.*;
import com.school.academicservice.exception.BadRequestException;
import com.school.academicservice.exception.ResourceNotFoundException;
import com.school.academicservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.rsocket.server.RSocketServerException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicAdminService {

    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final HouseRepository houseRepository;
    private final BatchRepository batchRepository;
    private final StudentAcademicRepository studentAcademicRepository;
    private final BatchStudentRepository batchStudentRepository;
   private final UserServiceClient userServiceClient;
    public ClassEntity createClass(CreateClassRequest request) {

        classRepository.findByNameAndAcademicYear(
                request.getName(), request.getAcademicYear()
        ).ifPresent(c -> {
            throw new RuntimeException("Class already exists");
        });

        ClassEntity cls = new ClassEntity();
        cls.setName(request.getName());
        cls.setAcademicYear(request.getAcademicYear());

        return classRepository.save(cls);
    }

    public SectionEntity createSection(CreateSectionRequest request) {

        ClassEntity cls = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        sectionRepository.findByNameAndClassEntity(request.getName(), cls)
                .ifPresent(s -> {
                    throw new BadRequestException("Section already exists for class");
                });

        SectionEntity section = new SectionEntity();
        section.setName(request.getName());
        section.setClassEntity(cls);

        return sectionRepository.save(section);
    }

    public HouseEntity createHouse(CreateHouseRequest request) {

        houseRepository.findByName(request.getName())
                .ifPresent(h -> {
                    throw new BadRequestException("House already exists");
                });

        HouseEntity house = new HouseEntity();
        house.setName(request.getName());

        return houseRepository.save(house);
    }

    public BatchEntity createBatch(CreateBatchRequest request) {

        batchRepository.findByName(request.getName())
                .ifPresent(b -> {
                    throw new BadRequestException("Batch already exists");
                });

        BatchEntity batch = new BatchEntity();
        batch.setName(request.getName());
        batch.setDescription(request.getDescription());

        return batchRepository.save(batch);
    }

    public void addStudentToBatch(AddStudentToBatchRequest request) {

        String role = userServiceClient.getUserRole(request.getStudentId())
                .block();

        if (role != null && role.equalsIgnoreCase("TEACHER")) {
            throw new BadRequestException("You cannot add a teacher to a batch");
        }

        BatchEntity batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));

        if (batchStudentRepository.existsByBatchEntity_IdAndStudentId(
                batch.getId(), request.getStudentId())) {
            throw new BadRequestException("Student already in batch");
        }

        BatchStudentEntity bs = new BatchStudentEntity();
        bs.setBatchEntity(batch);
        bs.setStudentId(request.getStudentId());

        batchStudentRepository.save(bs);
    }

    public StudentAcademicEntity assignStudentProfile(AssignStudentProfileRequest request) {

        StudentAcademicEntity academic = studentAcademicRepository
                .findByStudentId(request.getStudentId())
                .orElse(new StudentAcademicEntity());

        academic.setStudentId(request.getStudentId());
        academic.setClassEntity(classRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found")));

        academic.setSectionEntity(sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found")));

        academic.setHouseEntity(houseRepository.findById(request.getHouseId())
                .orElseThrow(() -> new ResourceNotFoundException("House not found")));

        StudentAcademicEntity savedAcademic = studentAcademicRepository.save(academic);

        batchStudentRepository.deleteByStudentId(request.getStudentId());

        if (request.getBatchIds() != null && !request.getBatchIds().isEmpty()) {
            List<BatchStudentEntity> mappings = request.getBatchIds().stream()
                    .map(batchId -> {
                        BatchEntity batch = batchRepository.findById(batchId)
                                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));

                        BatchStudentEntity bs = new BatchStudentEntity();
                        bs.setStudentId(request.getStudentId());
                        bs.setBatchEntity(batch);
                        return bs;
                    })
                    .toList();

            batchStudentRepository.saveAll(mappings);
        }

        return savedAcademic;
    }

    public BatchEntity updateBatch(Long batchId, UpdateBatchRequest request) {

        BatchEntity batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));

        batch.setName(request.getBatchName());
        batch.setDescription(request.getDescription());

        return batchRepository.save(batch);
    }
    public void deleteBatch(Long batchId) {

        BatchEntity batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));

        batchStudentRepository.deleteByBatchEntity_Id(batchId);

        batchRepository.delete(batch);
    }
    public void removeStudentFromBatch(Long batchId, Long studentId) {

        BatchStudentEntity bs = batchStudentRepository
                .findByBatchEntity_IdAndStudentId(batchId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found in this batch"));

        batchStudentRepository.delete(bs);
    }

    public void deleteProfile(Long studentId) {

        StudentAcademicEntity profile = studentAcademicRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        studentAcademicRepository.delete(profile);
    }

    public List<PendingStudentResponse> getPendingStudents() {

        List<UserResponse> allStudents = userServiceClient.getAllStudents();

        return allStudents.stream()
                .filter(student ->
                        studentAcademicRepository.findByStudentId(student.getId()).isEmpty()
                )
                .map(student -> new PendingStudentResponse(
                        student.getId(),
                        student.getName(),
                        student.getEmail()
                ))
                .toList();
    }
}

