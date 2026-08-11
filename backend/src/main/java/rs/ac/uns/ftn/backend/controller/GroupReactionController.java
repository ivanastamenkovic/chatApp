package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.ReactionDTO;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.AuthenticatedUserResolver;
import rs.ac.uns.ftn.backend.service.GroupReactionService;

import java.util.List;

@RestController
@RequestMapping("/api/group-reactions")
@RequiredArgsConstructor
public class GroupReactionController {

    private final GroupReactionService groupReactionService;
    private final AuthenticatedUserResolver userResolver;

    @PostMapping("/{messageId}")
    public ResponseEntity<List<ReactionDTO>> toggleReaction(
            @PathVariable Long messageId,
            @RequestBody String emoji,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(groupReactionService.toggleReaction(messageId, user, emoji));
    }

    @GetMapping("/{messageId}")
    public ResponseEntity<List<ReactionDTO>> getReactions(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(groupReactionService.getReactionDTOs(messageId, user.getId()));
    }
}