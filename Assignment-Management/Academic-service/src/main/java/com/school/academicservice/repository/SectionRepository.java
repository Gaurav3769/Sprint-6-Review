package com.school.academicservice.repository;

import com.school.academicservice.entity.SectionEntity;
import com.school.academicservice.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SectionRepository extends JpaRepository<SectionEntity, Long> {

    List<SectionEntity> findByClassEntity(ClassEntity classEntity);

    Optional<SectionEntity> findByNameAndClassEntity(String name, ClassEntity classEntity);
}
