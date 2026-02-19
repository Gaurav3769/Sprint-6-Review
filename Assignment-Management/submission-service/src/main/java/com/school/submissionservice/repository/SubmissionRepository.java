package com.school.submissionservice.repository;

import com.school.submissionservice.entity.SubmissionEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<SubmissionEntity, Long> {

    Optional<SubmissionEntity> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    List<SubmissionEntity> findByStudentId(Long studentId);
    List<SubmissionEntity> findByStudentId(Long studentId , Sort sort);

    List<SubmissionEntity> findByAssignmentId(Long assignmentId);

    List<SubmissionEntity> findByAssignmentIdIn(List<Long> assignmentIds) ;

    List<SubmissionEntity> findByAssignmentIdIn(List<Long> assignmentIds , Sort sort) ;

    List<SubmissionEntity> findByAssignmentIdInAndStatusIgnoreCase(List<Long> assignmentIds, String status);

    List<SubmissionEntity> findByStudentIdAndAssignmentIdInOrderBySubmittedAtDesc(
            Long studentId,
            List<Long> assignmentIds
    );


}

