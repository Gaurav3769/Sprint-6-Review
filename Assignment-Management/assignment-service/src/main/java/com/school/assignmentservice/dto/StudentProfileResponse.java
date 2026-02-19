package com.school.assignmentservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class StudentProfileResponse {
    private Long studentId;
    private Long classId;
    private Long sectionId;
    private Long houseId;
    private List<Long> batchIds;
}

