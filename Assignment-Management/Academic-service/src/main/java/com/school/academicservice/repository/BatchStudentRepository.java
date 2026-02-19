package com.school.academicservice.repository;

import com.school.academicservice.entity.BatchStudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BatchStudentRepository extends JpaRepository<BatchStudentEntity, Long> {

    List<BatchStudentEntity> findByBatchEntity_Id(Long batchId);

    List<BatchStudentEntity> findByStudentId(Long studentId);

    boolean existsByBatchEntity_IdAndStudentId(Long batchId, Long studentId);

    void deleteByBatchEntity_Id(Long batchId);
    Optional<BatchStudentEntity> findByBatchEntity_IdAndStudentId(Long batchId, Long studentId);

    void deleteByStudentId(Long studentId);

}

