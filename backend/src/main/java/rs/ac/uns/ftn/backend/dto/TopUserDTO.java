package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor
public class TopUserDTO {
    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String profilePicture;
    private long messageCount;
}
