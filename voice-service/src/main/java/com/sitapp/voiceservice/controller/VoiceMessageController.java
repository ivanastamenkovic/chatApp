package com.sitapp.voiceservice.controller;

import com.sitapp.voiceservice.dto.VoiceMessageDTO;
import com.sitapp.voiceservice.service.VoiceMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceMessageController {

    private final VoiceMessageService voiceMessageService;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<VoiceMessageDTO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("senderUsername") String senderUsername,
            @RequestParam(value = "receiverUsername", required = false) String receiverUsername,
            @RequestParam(value = "groupId", required = false) Long groupId,
            @RequestParam("durationSeconds") Integer durationSeconds) {

        VoiceMessageDTO result = voiceMessageService.upload(
                senderUsername, receiverUsername, groupId, durationSeconds, file);

        return ResponseEntity.ok(result);
    }
}