package rs.ac.uns.ftn.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_messages")
@Getter
@Setter
@NoArgsConstructor
public class GroupMessage extends AbstractMessage {

    private boolean system;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    @JsonBackReference
    private Group group;

    @ManyToOne
    @JoinColumn(name = "reply_to_id")
    private GroupMessage replyTo;
}