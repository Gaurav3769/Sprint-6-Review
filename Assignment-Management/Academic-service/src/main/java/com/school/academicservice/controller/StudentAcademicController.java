package com.school.academicservice.controller;

import com.school.academicservice.dto.StudentProfileResponse;
import com.school.academicservice.entity.StudentAcademicEntity;
import com.school.academicservice.repository.BatchStudentRepository;
import com.school.academicservice.repository.StudentAcademicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/academic/student")
@RequiredArgsConstructor
public class StudentAcademicController {

    private final StudentAcademicRepository studentAcademicRepository;
    private final BatchStudentRepository batchStudentRepository;

    @GetMapping("/{studentId}/profile")
    public StudentProfileResponse getStudentProfile(@PathVariable Long studentId) {

        StudentAcademicEntity academic = studentAcademicRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("Student academic profile not found"));

        List<Long> batchIds = batchStudentRepository.findByStudentId(studentId)
                .stream()
                .map(bs -> bs.getBatchEntity().getId())
                .toList();

        StudentProfileResponse response = new StudentProfileResponse();
        response.setStudentId(studentId);
        response.setClassId(academic.getClassEntity().getId());
        response.setSectionId(academic.getSectionEntity().getId());
        response.setHouseId(academic.getHouseEntity().getId());
        response.setBatchIds(batchIds);

        return response;
    }
}

