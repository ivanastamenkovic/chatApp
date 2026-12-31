package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.dto.ReactionDTO;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.Reaction;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.repository.MessageRepository;
import rs.ac.uns.ftn.backend.repository.ReactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final MessageRepository messageRepository;
    private final ConversationService conversationService;

    public List<ReactionDTO> toggleReaction(Long messageId, User user, String emoji) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found."));

        if (!conversationService.isParticipant(message.getConversation().getId(), user.getId())) {
            throw new RuntimeException("You are not a participant in this conversation.");
        }

        Optional<Reaction> existing = reactionRepository
                .findByMessageIdAndUserIdAndEmoji(messageId, user.getId(), emoji);

        if (existing.isPresent()) {
            reactionRepository.delete(existing.get());
        } else {
            Reaction reaction = new Reaction();
            reaction.setMessage(message);
            reaction.setUser(user);
            reaction.setEmoji(emoji);
            reactionRepository.save(reaction);
        }

        return getReactionDTOs(messageId, user.getId());
    }

    public List<ReactionDTO> getReactionDTOs(Long messageId, Long userId) {
        List<Reaction> reactions = reactionRepository.findByMessageId(messageId);

        return reactions.stream()
                .collect(Collectors.groupingBy(Reaction::getEmoji))
                .entrySet().stream()
                .map(e -> new ReactionDTO(
                        e.getKey(),
                        e.getValue().size(),
                        e.getValue().stream().anyMatch(r -> r.getUser().getId().equals(userId))
                ))
                .collect(Collectors.toList());
    }
}