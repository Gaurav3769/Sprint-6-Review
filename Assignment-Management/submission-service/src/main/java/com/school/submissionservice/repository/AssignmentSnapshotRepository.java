package com.school.submissionservice.repository;

import com.school.submissionservice.entity.AssignmentSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentSnapshotRepository extends JpaRepository<AssignmentSnapshot, Long> {
}
