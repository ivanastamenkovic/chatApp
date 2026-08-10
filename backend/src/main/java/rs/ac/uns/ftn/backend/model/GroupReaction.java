package rs.ac.uns.ftn.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_reactions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"group_message_id", "user_id", "emoji"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GroupReaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_message_id", nullable = false)
    private GroupMessage message;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String emoji;
}