package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ReactionDTO {
    private String emoji;
    private long count;
    private boolean reactedByMe;
}