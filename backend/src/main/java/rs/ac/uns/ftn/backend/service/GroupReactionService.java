package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.dto.ReactionDTO;
import rs.ac.uns.ftn.backend.model.GroupMessage;
import rs.ac.uns.ftn.backend.model.GroupReaction;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.repository.GroupMemberRepository;
import rs.ac.uns.ftn.backend.repository.GroupMessageRepository;
import rs.ac.uns.ftn.backend.repository.GroupReactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupReactionService {

    private final GroupReactionRepository groupReactionRepository;
    private final GroupMessageRepository groupMessageRepository;
    private final GroupMemberRepository groupMemberRepository;

    public List<ReactionDTO> toggleReaction(Long messageId, User user, String emoji) {
        GroupMessage message = groupMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found."));

        if (!groupMemberRepository.existsByGroupAndUser(message.getGroup(), user)) {
            throw new RuntimeException("You are not a member of this group.");
        }

        Optional<GroupReaction> existing = groupReactionRepository
                .findByMessageIdAndUserIdAndEmoji(messageId, user.getId(), emoji);

        if (existing.isPresent()) {
            groupReactionRepository.delete(existing.get());
        } else {
            GroupReaction reaction = new GroupReaction();
            reaction.setMessage(message);
            reaction.setUser(user);
            reaction.setEmoji(emoji);
            groupReactionRepository.save(reaction);
        }

        return getReactionDTOs(messageId, user.getId());
    }

    public List<ReactionDTO> getReactionDTOs(Long messageId, Long userId) {
        List<GroupReaction> reactions = groupReactionRepository.findByMessageId(messageId);

        return reactions.stream()
                .collect(Collectors.groupingBy(GroupReaction::getEmoji))
                .entrySet().stream()
                .map(e -> new ReactionDTO(
                        e.getKey(),
                        e.getValue().size(),
                        e.getValue().stream().anyMatch(r -> r.getUser().getId().equals(userId))
                ))
                .collect(Collectors.toList());
    }
}