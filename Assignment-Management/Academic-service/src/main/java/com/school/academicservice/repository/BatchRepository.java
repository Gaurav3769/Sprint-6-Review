package com.school.academicservice.repository;

import com.school.academicservice.entity.BatchEntity;
import com.school.academicservice.entity.SectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<BatchEntity, Long> {

    Optional<BatchEntity> findByName(String name);

}
