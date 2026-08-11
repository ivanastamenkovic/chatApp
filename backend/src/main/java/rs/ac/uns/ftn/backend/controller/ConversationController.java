package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.ConversationDTO;
import rs.ac.uns.ftn.backend.model.Conversation;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.AuthenticatedUserResolver;
import rs.ac.uns.ftn.backend.service.ConversationService;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final AuthenticatedUserResolver userResolver;

    @GetMapping
    public ResponseEntity<List<ConversationDTO>> getMyConversations(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(conversationService.getUserConversationsWithUnread(user.getId()));
    }

    @PostMapping("/start/{otherUserId}")
    public ResponseEntity<Conversation> startConversation(
            @PathVariable Long otherUserId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        Conversation conversation = conversationService
                .getOrCreateConversation(user.getId(), otherUserId);
        return ResponseEntity.ok(conversation);
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String authHeader,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        conversationService.deleteConversation(conversationId, user.getId(), authHeader);
        return ResponseEntity.noContent().build();
    }
}