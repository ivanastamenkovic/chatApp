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
@RequestMapping("/api/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionRepository reactionRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;

    @PostMapping("/{messageId}")
    public ResponseEntity<List<ReactionDTO>> toggleReaction(
            @PathVariable Long messageId,
            @RequestBody String emoji,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));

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

        return ResponseEntity.ok(getReactionDTOs(messageId, user.getId()));
    }

    private List<ReactionDTO> getReactionDTOs(Long messageId, Long userId) {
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