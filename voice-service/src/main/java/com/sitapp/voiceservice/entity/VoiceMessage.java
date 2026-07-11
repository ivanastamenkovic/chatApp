package com.sitapp.voiceservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "voice_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoiceMessage {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String senderUsername;

    @Column
    private String receiverUsername;

    @Column
    private Long groupId;

    @Column(nullable = false)
    private String storedFileName;

    @Column(nullable = false)
    private String originalFormat;

    @Column(nullable = false)
    private Integer durationSeconds;

    @Column(nullable = false)
    private Long fileSizeBytes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean deleted;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = false;
        }
    }

    public boolean isGroupMessage() {
        return groupId != null;
    }
}