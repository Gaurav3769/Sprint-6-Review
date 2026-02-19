package com.school.assignmentservice.repository;

import com.school.assignmentservice.entity.McqQuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface McqQuestionRepository extends JpaRepository<McqQuestionEntity, Long> {
    List<McqQuestionEntity> findByAssignmentId(Long assignmentId);
    void deleteByAssignmentId(Long assignmentId);

}

