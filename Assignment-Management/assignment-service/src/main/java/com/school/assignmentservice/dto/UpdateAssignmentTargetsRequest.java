
package com.school.assignmentservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class UpdateAssignmentTargetsRequest {
    private List<AssignmentTargetRequest> targets;
}
