package rs.ac.uns.ftn.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "group_messages")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GroupMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    private LocalDateTime sentAt;

    private boolean system;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonBackReference
    private Group group;

    @ManyToOne
    @JoinColumn(name = "reply_to_id")
    private GroupMessage replyTo;

    private boolean starred;

    @Column(nullable = false)
    private boolean forwarded = false;

    @Column
    private String voiceMessageId;

    @Column
    private Integer voiceDurationSeconds;
}