package com.school.submissionservice.repository;

import com.school.submissionservice.entity.McqSubmissionAnswerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface McqSubmissionAnswerRepository extends JpaRepository<McqSubmissionAnswerEntity, Long> {

    List<McqSubmissionAnswerEntity> findBySubmissionId(Long submissionId);
}
