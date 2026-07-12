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
            throw new IllegalArgumentException("Audio fajl je obavezan.");
        }
        boolean hasReceiver = receiverUsername != null && !receiverUsername.isBlank();
        boolean hasGroup = groupId != null;
        if (hasReceiver == hasGroup) {
            throw new IllegalArgumentException("Mora biti zadat tacno jedan od: primalac ili groupId.");
        }
        if (durationSeconds == null || durationSeconds <= 0) {
            throw new IllegalArgumentException("Trajanje glasovne poruke je obavezno.");
        }

        String storedFileName = fileStorageService.store(file);
        String extension = extractExtension(file.getOriginalFilename());

        VoiceMessage voiceMessage = VoiceMessage.builder()
                .senderUsername(senderUsername)
                .receiverUsername(hasReceiver ? receiverUsername : null)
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
        VoiceMessage vm = voiceMessageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Glasovna poruka nije pronadjena."));
        if (Boolean.TRUE.equals(vm.getDeleted())) {
            throw new NoSuchElementException("Glasovna poruka je obrisana.");
        }
        return vm;
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "webm";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
    }

    public void delete(UUID id) {
        VoiceMessage vm = voiceMessageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Glasovna poruka nije pronadjena."));

        if (Boolean.TRUE.equals(vm.getDeleted())) {
            return;
        }

        fileStorageService.delete(vm.getStoredFileName());
        vm.setDeleted(true);
        voiceMessageRepository.save(vm);
    }

    public void assertAccess(VoiceMessage vm, String username, String rawToken) {
        if (vm.isGroupMessage()) {
            boolean isMember = accessControlService.isGroupMember(vm.getGroupId(), rawToken);
            if (!isMember) {
                throw new SecurityException("Niste clan ove grupe.");
            }
        } else {
            boolean isParticipant = username.equals(vm.getSenderUsername())
                    || username.equals(vm.getReceiverUsername());
            if (!isParticipant) {
                throw new SecurityException("Niste ucesnik ovog razgovora.");
            }
        }
    }

    public VoiceMessageDTO clone(UUID sourceId, String requesterUsername, String rawToken,
                                 String receiverUsername, Long groupId) {
        VoiceMessage source = getPlayable(sourceId);
        assertAccess(source, requesterUsername, rawToken);

        boolean hasReceiver = receiverUsername != null && !receiverUsername.isBlank();
        boolean hasGroup = groupId != null;
        if (hasReceiver == hasGroup) {
            throw new IllegalArgumentException("Mora biti zadat tacno jedan od: primalac ili groupId.");
        }

        VoiceMessage clone = VoiceMessage.builder()
                .senderUsername(requesterUsername)
                .receiverUsername(hasReceiver ? receiverUsername : null)
                .groupId(hasGroup ? groupId : null)
                .storedFileName(source.getStoredFileName())
                .originalFormat(source.getOriginalFormat())
                .durationSeconds(source.getDurationSeconds())
                .fileSizeBytes(source.getFileSizeBytes())
                .build();

        clone = voiceMessageRepository.save(clone);
        return VoiceMessageDTO.fromEntity(clone);
    }
}