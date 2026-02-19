package com.school.assignmentservice.repository;

import com.school.assignmentservice.entity.AssignmentTargetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentTargetRepository extends JpaRepository<AssignmentTargetEntity, Long> {
    List<AssignmentTargetEntity> findByAssignmentId(Long assignmentId);
    List<AssignmentTargetEntity> findByTargetTypeAndTargetId(String targetType, Long targetId);

    List<AssignmentTargetEntity> findByTargetType(String targetType);

    List<AssignmentTargetEntity> findByTargetTypeAndTargetIdIn(String targetType, List<Long> targetIds);
    void deleteByAssignmentId(Long assignmentId);

}
