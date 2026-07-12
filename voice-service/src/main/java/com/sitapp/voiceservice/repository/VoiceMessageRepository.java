package com.sitapp.voiceservice.repository;

import com.sitapp.voiceservice.entity.VoiceMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VoiceMessageRepository extends JpaRepository<VoiceMessage, UUID> {

    boolean existsByStoredFileNameAndDeletedFalse(String storedFileName);
}