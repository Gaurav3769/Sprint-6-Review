package com.school.academicservice.repository;

import com.school.academicservice.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    Optional<ClassEntity> findByNameAndAcademicYear(String name, String academicYear);
}
