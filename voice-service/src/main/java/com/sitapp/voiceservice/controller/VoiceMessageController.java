package com.sitapp.voiceservice.controller;

import com.sitapp.voiceservice.dto.VoiceMessageDTO;
import com.sitapp.voiceservice.entity.VoiceMessage;
import com.sitapp.voiceservice.repository.VoiceMessageRepository;
import com.sitapp.voiceservice.service.FileStorageService;
import com.sitapp.voiceservice.service.VoiceMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceMessageController {

    private final VoiceMessageService voiceMessageService;
    private final FileStorageService fileStorageService;
    private final VoiceMessageRepository voiceMessageRepository;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<VoiceMessageDTO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "receiverUsername", required = false) String receiverUsername,
            @RequestParam(value = "groupId", required = false) Long groupId,
            @RequestParam("durationSeconds") Integer durationSeconds,
            @org.springframework.security.core.annotation.AuthenticationPrincipal String senderUsername) {

        VoiceMessageDTO result = voiceMessageService.upload(
                senderUsername, receiverUsername, groupId, durationSeconds, file);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<ResourceRegion> stream(
            @PathVariable UUID id,
            @RequestHeader HttpHeaders headers,
            @org.springframework.security.core.annotation.AuthenticationPrincipal String username,
            jakarta.servlet.http.HttpServletRequest request) throws java.io.IOException {

        VoiceMessage vm = voiceMessageService.getPlayable(id);

        String rawToken = com.sitapp.voiceservice.security.TokenExtractor.extract(request);
        voiceMessageService.assertAccess(vm, username, rawToken);

        UrlResource audio = fileStorageService.loadAsResource(vm.getStoredFileName());

        long contentLength = audio.contentLength();
        MediaType contentType = MediaType.parseMediaType(resolveContentType(vm.getOriginalFormat()));

        List<HttpRange> ranges = headers.getRange();
        ResourceRegion region;
        HttpStatus status;

        if (ranges.isEmpty()) {
            region = new ResourceRegion(audio, 0, contentLength);
            status = HttpStatus.OK;
        } else {
            HttpRange range = ranges.get(0);
            region = range.toResourceRegion(audio);
            status = HttpStatus.PARTIAL_CONTENT;
        }

        return ResponseEntity.status(status)
                .contentType(contentType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(region);
    }

    private String resolveContentType(String format) {
        return switch (format.toLowerCase()) {
            case "mp3" -> "audio/mpeg";
            case "wav" -> "audio/wav";
            case "ogg" -> "audio/ogg";
            default -> "audio/webm";
        };
    }

    @PostMapping("/{id}/clone")
    public ResponseEntity<VoiceMessageDTO> clone(
            @PathVariable UUID id,
            @RequestParam(value = "receiverUsername", required = false) String receiverUsername,
            @RequestParam(value = "groupId", required = false) Long groupId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal String username,
            jakarta.servlet.http.HttpServletRequest request) {

        String rawToken = com.sitapp.voiceservice.security.TokenExtractor.extract(request);
        VoiceMessageDTO result = voiceMessageService.clone(id, username, rawToken, receiverUsername, groupId);
        return ResponseEntity.ok(result);
    }

    public void delete(UUID id) {
        VoiceMessage vm = voiceMessageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Glasovna poruka nije pronadjena."));

        if (Boolean.TRUE.equals(vm.getDeleted())) {
            return;
        }

        vm.setDeleted(true);
        voiceMessageRepository.save(vm);

        boolean stillReferenced = voiceMessageRepository
                .existsByStoredFileNameAndDeletedFalse(vm.getStoredFileName());
        if (!stillReferenced) {
            fileStorageService.delete(vm.getStoredFileName());
        }
    }
}