package com.school.academicservice.repository;

import com.school.academicservice.entity.BatchEntity;
import com.school.academicservice.entity.SectionEntity;
import com.school.academicservice.entity.StudentAcademicEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentAcademicRepository extends JpaRepository<StudentAcademicEntity, Long> {

    Optional<StudentAcademicEntity> findByStudentId(Long studentId);

    List<StudentAcademicEntity> findByClassEntity_Id(Long classId);

    List<StudentAcademicEntity> findBySectionEntity_Id(Long sectionId);

    List<StudentAcademicEntity> findByHouseEntity_Id(Long houseId);

    List<StudentAcademicEntity> findBySectionEntity(SectionEntity sectionEntity);

}
