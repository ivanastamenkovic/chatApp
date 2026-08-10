package rs.ac.uns.ftn.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.LocalDateTime;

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
    @JsonBackReference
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