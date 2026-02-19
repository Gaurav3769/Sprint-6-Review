package com.school.assignmentservice.repository;

import com.school.assignmentservice.entity.AssignmentEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, Long> {
    List<AssignmentEntity> findByTeacherId(Long teacherId , Sort sort);

    @Query("SELECT a.id FROM AssignmentEntity a WHERE a.teacherId = :teacherId")
    List<Long> findIdsByTeacherId(@Param("teacherId") Long teacherId);

}

