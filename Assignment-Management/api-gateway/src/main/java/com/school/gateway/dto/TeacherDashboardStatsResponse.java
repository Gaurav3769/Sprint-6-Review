package  com.school.gateway.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeacherDashboardStatsResponse {
    private Long totalAssignments;
    private Long totalSubmissions;
}
