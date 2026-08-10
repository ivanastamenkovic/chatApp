package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
public class TimeSeriesPointDTO {
    private String label;
    private long messageCount;
}
