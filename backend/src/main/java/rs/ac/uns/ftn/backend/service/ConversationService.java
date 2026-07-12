package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import rs.ac.uns.ftn.backend.dto.ConversationDTO;
import rs.ac.uns.ftn.backend.model.Conversation;
import rs.ac.uns.ftn.backend.model.MessageStatus;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.repository.ConversationRepository;
import rs.ac.uns.ftn.backend.repository.MessageRepository;
import rs.ac.uns.ftn.backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public Conversation getOrCreateConversation(Long userId1, Long userId2) {
        return conversationRepository.findByUsers(userId1, userId2)
                .orElseGet(() -> {
                    User user1 = userRepository.findById(userId1)
                            .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
                    User user2 = userRepository.findById(userId2)
                            .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

                    Conversation conversation = new Conversation();
                    conversation.setUser1(user1);
                    conversation.setUser2(user2);
                    conversation.setCreatedAt(LocalDateTime.now());
                    return conversationRepository.save(conversation);
                });
    }

    public List<Conversation> getUserConversations(Long userId) {
        return conversationRepository.findAllByUserId(userId);
    }

    public Conversation findById(Long id) {
        return conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Razgovor nije pronađen."));
    }

    public void updateLastMessageAt(Long conversationId) {
        Conversation conversation = findById(conversationId);
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
    }

    public List<ConversationDTO> getUserConversationsWithUnread(Long userId) {
        return conversationRepository.findAllByUserId(userId).stream()
                .map(conv -> new ConversationDTO(
                        conv.getId(),
                        conv.getUser1(),
                        conv.getUser2(),
                        conv.getCreatedAt(),
                        conv.getLastMessageAt(),
                        messageRepository.countUnreadMessages(conv.getId(), userId, MessageStatus.READ)
                ))
                .toList();
    }

    public boolean isParticipant(Long conversationId, Long userId) {
        Conversation conversation = findById(conversationId);
        return conversation.getUser1().getId().equals(userId)
                || conversation.getUser2().getId().equals(userId);
    }

    private final RestTemplate restTemplate;

    @org.springframework.beans.factory.annotation.Value("${voice-service.base-url}")
    private String voiceServiceBaseUrl;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ConversationService.class);

    public void deleteConversation(Long conversationId, Long userId, String rawToken) {
        Conversation conversation = findById(conversationId);

        boolean isParticipant = conversation.getUser1().getId().equals(userId)
                || conversation.getUser2().getId().equals(userId);
        if (!isParticipant) {
            throw new RuntimeException("Niste učesnik ovog razgovora.");
        }

        List<rs.ac.uns.ftn.backend.model.Message> messages =
                messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);

        for (rs.ac.uns.ftn.backend.model.Message m : messages) {
            if (m.getVoiceMessageId() != null) {
                deleteVoiceFile(m.getVoiceMessageId(), rawToken);
            }
        }

        conversationRepository.delete(conversation);
    }

    private void deleteVoiceFile(String voiceMessageId, String rawToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", rawToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(
                    voiceServiceBaseUrl + "/api/voice/" + voiceMessageId,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );
        } catch (org.springframework.web.client.RestClientException e) {
            log.error("Brisanje voice fajla {} nije uspelo: {}", voiceMessageId, e.getMessage());
        }
    }
}