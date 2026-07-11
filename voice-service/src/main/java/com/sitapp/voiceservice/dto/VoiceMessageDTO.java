package com.sitapp.voiceservice.dto;

import com.sitapp.voiceservice.entity.VoiceMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class VoiceMessageDTO {

    private UUID id;
    private String senderUsername;
    private String receiverUsername;
    private Long groupId;
    private Integer durationSeconds;
    private Long fileSizeBytes;
    private LocalDateTime createdAt;
    private String streamUrl;

    public static VoiceMessageDTO fromEntity(VoiceMessage vm) {
        return new VoiceMessageDTO(
                vm.getId(),
                vm.getSenderUsername(),
                vm.getReceiverUsername(),
                vm.getGroupId(),
                vm.getDurationSeconds(),
                vm.getFileSizeBytes(),
                vm.getCreatedAt(),
                "/api/voice/" + vm.getId() + "/stream"
        );
    }
}