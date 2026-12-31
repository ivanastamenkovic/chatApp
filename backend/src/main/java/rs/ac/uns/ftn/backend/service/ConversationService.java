package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.dto.ConversationDTO;
import rs.ac.uns.ftn.backend.model.Conversation;
import rs.ac.uns.ftn.backend.model.Message;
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
    private final VoiceFileClient voiceFileClient;

    public Conversation getOrCreateConversation(Long userId1, Long userId2) {
        return conversationRepository.findByUsers(userId1, userId2)
                .orElseGet(() -> {
                    User user1 = userRepository.findById(userId1)
                            .orElseThrow(() -> new RuntimeException("User not found."));
                    User user2 = userRepository.findById(userId2)
                            .orElseThrow(() -> new RuntimeException("User not found."));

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
                .orElseThrow(() -> new RuntimeException("Conversation not found."));
    }

    public void updateLastMessageAt(Long conversationId) {
        Conversation conversation = findById(conversationId);
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
    }

    public List<ConversationDTO> getUserConversationsWithUnread(Long userId) {
        return conversationRepository.findAllByUserId(userId).stream()
                .map(conv -> ConversationDTO.fromConversation(
                        conv,
                        messageRepository.countUnreadMessages(conv.getId(), userId, MessageStatus.READ)
                ))
                .toList();
    }

    public boolean isParticipant(Long conversationId, Long userId) {
        Conversation conversation = findById(conversationId);
        return conversation.getUser1().getId().equals(userId)
                || conversation.getUser2().getId().equals(userId);
    }

    public void deleteConversation(Long conversationId, Long userId, String rawToken) {
        Conversation conversation = findById(conversationId);

        if (!isParticipant(conversationId, userId)) {
            throw new RuntimeException("You are not a participant in this conversation.");
        }

        List<Message> messages = messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);

        for (Message m : messages) {
            if (m.getVoiceMessageId() != null) {
                voiceFileClient.deleteVoiceFile(m.getVoiceMessageId(), rawToken);
            }
        }

        conversationRepository.delete(conversation);
    }
}