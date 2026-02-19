package com.school.submissionservice.service;

import com.school.submissionservice.client.AssignmentClient;
import com.school.submissionservice.dto.TeacherSubmissionSummaryDto;
import com.school.submissionservice.entity.SubmissionEntity;
import com.school.submissionservice.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherDashboardService {

    private final AssignmentClient assignmentClient;
    private final SubmissionRepository submissionRepository;

    public TeacherSubmissionSummaryDto getTeacherSummary(Long teacherId) {

        List<Long> assignmentIds = assignmentClient.getAssignmentIdsByTeacher(teacherId).block();

        if (assignmentIds == null || assignmentIds.isEmpty()) {
            TeacherSubmissionSummaryDto dto = new TeacherSubmissionSummaryDto();
            dto.setTeacherId(teacherId);
            dto.setTotalSubmissions(0);
            dto.setTotalSubmitted(0);
            dto.setTotalLate(0);
            dto.setAssignmentWiseSubmissionCount(Map.of());
            return dto;
        }

        List<SubmissionEntity> submissions = submissionRepository.findByAssignmentIdIn(assignmentIds);

        long total = submissions.size();
        long submittedCount = submissions.stream()
                .filter(s -> "SUBMITTED".equalsIgnoreCase(s.getStatus()))
                .count();

        long lateCount = submissions.stream()
                .filter(s -> "LATE".equalsIgnoreCase(s.getStatus()))
                .count();

        Map<Long, Long> assignmentWiseCount = submissions.stream()
                .collect(Collectors.groupingBy(
                        SubmissionEntity::getAssignmentId,
                        Collectors.counting()
                ));

        TeacherSubmissionSummaryDto dto = new TeacherSubmissionSummaryDto();
        dto.setTeacherId(teacherId);
        dto.setTotalSubmissions(total);
        dto.setTotalSubmitted(submittedCount);
        dto.setTotalLate(lateCount);
        dto.setAssignmentWiseSubmissionCount(assignmentWiseCount);

        return dto;
    }
}
