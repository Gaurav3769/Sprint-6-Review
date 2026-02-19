package com.school.academicservice.repository;

import com.school.academicservice.entity.HouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HouseRepository extends JpaRepository<HouseEntity, Long> {

    Optional<HouseEntity> findByName(String name);
}
