package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter @AllArgsConstructor
public class AnalyticsSummaryDTO {
    private long totalUsers;
    private long activeUsers;
    private long totalMessages;
    private long totalGroups;
    private List<TopUserDTO> topUsers;
    private List<TopGroupDTO> topGroups;
    private List<TimeSeriesPointDTO> timeSeries;
}
