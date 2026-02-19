package com.school.assignmentservice.service;

import com.school.assignmentservice.client.AcademicClient;
import com.school.assignmentservice.dto.StudentProfileResponse;
import com.school.assignmentservice.entity.AssignmentEntity;
import com.school.assignmentservice.exception.ResourceNotFoundException;
import com.school.assignmentservice.repository.AssignmentRepository;
import com.school.assignmentservice.repository.AssignmentTargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentAssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentTargetRepository targetRepository;
    private final AcademicClient academicClient;

    public List<AssignmentEntity> getMyAssignments(Long studentId) {

        StudentProfileResponse profile = academicClient.getStudentProfile(studentId).block();

        if (profile == null) {
            throw new ResourceNotFoundException("Student profile not found");
        }

        Set<Long> assignmentIds = new HashSet<>();

        targetRepository.findByTargetType("ALL")
                .forEach(t -> assignmentIds.add(t.getAssignmentId()));


        targetRepository.findByTargetTypeAndTargetId("CLASS", profile.getClassId())
                .forEach(t -> assignmentIds.add(t.getAssignmentId()));

        targetRepository.findByTargetTypeAndTargetId("SECTION", profile.getSectionId())
                .forEach(t -> assignmentIds.add(t.getAssignmentId()));

        targetRepository.findByTargetTypeAndTargetId("HOUSE", profile.getHouseId())
                .forEach(t -> assignmentIds.add(t.getAssignmentId()));

        targetRepository.findByTargetTypeAndTargetId("STUDENT", studentId)
                .forEach(t -> assignmentIds.add(t.getAssignmentId()));

        if (profile.getBatchIds() != null && !profile.getBatchIds().isEmpty()) {
            targetRepository.findByTargetTypeAndTargetIdIn("BATCH", profile.getBatchIds())
                    .forEach(t -> assignmentIds.add(t.getAssignmentId()));
        }

        return assignmentRepository.findAllById(assignmentIds)
                .stream()
                .sorted(Comparator.comparing(
                        AssignmentEntity::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed())
                .toList();

    }
}
