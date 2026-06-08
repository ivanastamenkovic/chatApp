package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.model.Conversation;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.repository.ConversationRepository;
import rs.ac.uns.ftn.backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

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
}