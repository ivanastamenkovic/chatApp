package com.sitapp.voiceservice.service;

import com.sitapp.voiceservice.dto.VoiceMessageDTO;
import com.sitapp.voiceservice.entity.VoiceMessage;
import com.sitapp.voiceservice.repository.VoiceMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoiceMessageService {

    private final VoiceMessageRepository voiceMessageRepository;
    private final FileStorageService fileStorageService;
    private final AccessControlService accessControlService;

    public VoiceMessageDTO upload(String senderUsername, String receiverUsername, Long groupId,
                                  Integer durationSeconds, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Audio file is required.");
        }
        boolean hasGroup = validateExactlyOneTarget(receiverUsername, groupId);
        if (durationSeconds == null || durationSeconds <= 0) {
            throw new IllegalArgumentException("Voice message duration is required.");
        }

        String storedFileName = fileStorageService.store(file);
        String extension = extractExtension(file.getOriginalFilename());

        VoiceMessage voiceMessage = VoiceMessage.builder()
                .senderUsername(senderUsername)
                .receiverUsername(hasGroup ? null : receiverUsername)
                .groupId(hasGroup ? groupId : null)
                .storedFileName(storedFileName)
                .originalFormat(extension)
                .durationSeconds(durationSeconds)
                .fileSizeBytes(file.getSize())
                .build();

        voiceMessage = voiceMessageRepository.save(voiceMessage);
        return VoiceMessageDTO.fromEntity(voiceMessage);
    }

    public VoiceMessage getPlayable(UUID id) {
        VoiceMessage vm = getByIdOrThrow(id);
        if (Boolean.TRUE.equals(vm.getDeleted())) {
            throw new NoSuchElementException("Voice message has been deleted.");
        }
        return vm;
    }

    public void delete(UUID id) {
        VoiceMessage vm = getByIdOrThrow(id);

        if (Boolean.TRUE.equals(vm.getDeleted())) {
            return;
        }

        vm.setDeleted(true);
        voiceMessageRepository.save(vm);

        boolean stillReferenced = voiceMessageRepository.existsByStoredFileNameAndDeletedFalse(vm.getStoredFileName());
        if (!stillReferenced) {
            fileStorageService.delete(vm.getStoredFileName());
        }
    }

    public void assertAccess(VoiceMessage vm, String username, String rawToken) {
        if (vm.isGroupMessage()) {
            boolean isMember = accessControlService.isGroupMember(vm.getGroupId(), rawToken);
            if (!isMember) {
                throw new SecurityException("You are not a member of this group.");
            }
        } else {
            boolean isParticipant = username.equals(vm.getSenderUsername())
                    || username.equals(vm.getReceiverUsername());
            if (!isParticipant) {
                throw new SecurityException("You are not a participant in this conversation.");
            }
        }
    }

    public VoiceMessageDTO clone(UUID sourceId, String requesterUsername, String rawToken,
                                 String receiverUsername, Long groupId) {
        VoiceMessage source = getPlayable(sourceId);
        assertAccess(source, requesterUsername, rawToken);

        boolean hasGroup = validateExactlyOneTarget(receiverUsername, groupId);

        VoiceMessage clone = VoiceMessage.builder()
                .senderUsername(requesterUsername)
                .receiverUsername(hasGroup ? null : receiverUsername)
                .groupId(hasGroup ? groupId : null)
                .storedFileName(source.getStoredFileName())
                .originalFormat(source.getOriginalFormat())
                .durationSeconds(source.getDurationSeconds())
                .fileSizeBytes(source.getFileSizeBytes())
                .build();

        clone = voiceMessageRepository.save(clone);
        return VoiceMessageDTO.fromEntity(clone);
    }

    private VoiceMessage getByIdOrThrow(UUID id) {
        return voiceMessageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Voice message not found."));
    }

    private boolean validateExactlyOneTarget(String receiverUsername, Long groupId) {
        boolean hasReceiver = receiverUsername != null && !receiverUsername.isBlank();
        boolean hasGroup = groupId != null;
        if (hasReceiver == hasGroup) {
            throw new IllegalArgumentException("Exactly one of receiverUsername or groupId must be provided.");
        }
        return hasGroup;
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "webm";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
    }
}