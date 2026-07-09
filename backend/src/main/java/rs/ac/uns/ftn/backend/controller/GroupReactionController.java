package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.ReactionDTO;
import rs.ac.uns.ftn.backend.model.*;
import rs.ac.uns.ftn.backend.repository.*;
import rs.ac.uns.ftn.backend.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/group-reactions")
@RequiredArgsConstructor
public class GroupReactionController {

    private final GroupReactionRepository groupReactionRepository;
    private final GroupMessageRepository groupMessageRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserService userService;

    @PostMapping("/{messageId}")
    public ResponseEntity<List<ReactionDTO>> toggleReaction(
            @PathVariable Long messageId,
            @RequestBody String emoji,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        GroupMessage message = groupMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));

        if (!groupMemberRepository.existsByGroupAndUser(message.getGroup(), user)) {
            throw new RuntimeException("Niste član ove grupe.");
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

        return ResponseEntity.ok(getReactionDTOs(messageId, user.getId()));
    }

    @GetMapping("/{messageId}")
    public ResponseEntity<List<ReactionDTO>> getReactions(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return ResponseEntity.ok(getReactionDTOs(messageId, user.getId()));
    }

    private List<ReactionDTO> getReactionDTOs(Long messageId, Long userId) {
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