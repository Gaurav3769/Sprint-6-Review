package com.school.academicservice.dto;

import lombok.Data;

@Data
public class UpdateBatchRequest {
    private String batchName;
    private String description;
}
