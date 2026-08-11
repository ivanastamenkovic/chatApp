package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.dto.MessageDTO;
import rs.ac.uns.ftn.backend.model.Conversation;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.MessageStatus;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.model.UserStatus;
import rs.ac.uns.ftn.backend.repository.MessageRepository;
import rs.ac.uns.ftn.backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;
    private final VoiceFileClient voiceFileClient;

    public Message sendMessage(Long senderId, Long conversationId, String content, Long replyToId,
                               boolean forwarded, String voiceMessageId, Integer voiceDurationSeconds) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        if (sender.getStatus() == UserStatus.BLOCKED) {
            throw new RuntimeException("Blokirani korisnici ne mogu da šalju poruke.");
        }

        Conversation conversation = conversationService.findById(conversationId);

        Message message = new Message();
        message.setSender(sender);
        message.setConversation(conversation);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);
        message.setStarred(false);
        message.setForwarded(forwarded);
        message.setVoiceMessageId(voiceMessageId);
        message.setVoiceDurationSeconds(voiceDurationSeconds);

        if (replyToId != null) {
            messageRepository.findById(replyToId).ifPresent(message::setReplyTo);
        }

        Message saved = messageRepository.save(message);
        conversationService.updateLastMessageAt(conversationId);

        User receiver = conversation.getUser1().getId().equals(senderId)
                ? conversation.getUser2()
                : conversation.getUser1();

        MessageDTO payload = MessageDTO.fromMessage(saved, senderId);
        messagingTemplate.convertAndSendToUser(receiver.getUsername(), "/queue/messages", payload);
        messagingTemplate.convertAndSendToUser(sender.getUsername(), "/queue/messages", payload);

        return saved;
    }

    public List<Message> getMessages(Long conversationId, Long userId) {
        List<Message> messages = messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);

        messages.stream()
                .filter(m -> !m.getSender().getId().equals(userId)
                        && m.getStatus() == MessageStatus.SENT)
                .forEach(m -> {
                    m.setStatus(MessageStatus.DELIVERED);
                    messageRepository.save(m);
                });

        return messages;
    }

    public Long getUnreadCount(Long conversationId, Long userId) {
        return messageRepository.countUnreadMessages(conversationId, userId, MessageStatus.READ);
    }

    public void markAsRead(Long conversationId, Long userId) {
        List<Message> messages = messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);

        messages.stream()
                .filter(m -> !m.getSender().getId().equals(userId)
                        && m.getStatus() != MessageStatus.READ)
                .forEach(m -> {
                    m.setStatus(MessageStatus.READ);
                    messageRepository.save(m);
                });
    }

    public Message toggleStar(Long messageId, Long userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));
        message.setStarred(!message.isStarred());
        return messageRepository.save(message);
    }

    public List<Message> getStarredMessages(Long userId) {
        return messageRepository.findStarredByUserId(userId);
    }

    public void deleteMessage(Long messageId, String rawToken) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));

        if (message.getVoiceMessageId() != null) {
            voiceFileClient.deleteVoiceFile(message.getVoiceMessageId(), rawToken);
        }

        messageRepository.delete(message);
    }
}