package com.school.evaluationservice.repository;

import com.school.evaluationservice.entity.EvaluationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluationRepository extends JpaRepository<EvaluationEntity, Long> {

    Optional<EvaluationEntity> findBySubmissionId(Long submissionId);

    List<EvaluationEntity> findByStudentId(Long studentId);

    List<EvaluationEntity> findByAssignmentId(Long assignmentId);

    boolean existsBySubmissionId(Long submissionId);
    Long countByTeacherIdAndStatus(Long teacherId, String status);

}
