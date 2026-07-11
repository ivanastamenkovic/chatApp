package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor
public class TopGroupDTO {
    private Long id;
    private String name;
    private String picture;
    private long messageCount;
}
