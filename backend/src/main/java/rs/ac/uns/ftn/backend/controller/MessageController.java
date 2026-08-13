package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.MessageDTO;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.AuthenticatedUserResolver;
import rs.ac.uns.ftn.backend.service.MessageService;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final AuthenticatedUserResolver userResolver;

    @PostMapping("/send/{conversationId}")
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Long conversationId,
            @RequestBody String content,
            @RequestParam(required = false) Long replyToId,
            @RequestParam(required = false, defaultValue = "false") boolean forwarded,
            @RequestParam(required = false) String voiceMessageId,
            @RequestParam(required = false) Integer voiceDurationSeconds,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        MessageDTO message = messageService.sendMessage(
                user.getId(), conversationId, content, replyToId, forwarded, voiceMessageId, voiceDurationSeconds);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(messageService.getMessages(conversationId, user.getId()));
    }

    @PutMapping("/read/{conversationId}")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        messageService.markAsRead(conversationId, user.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread/{conversationId}")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(messageService.getUnreadCount(conversationId, user.getId()));
    }

    @PutMapping("/{messageId}/star")
    public ResponseEntity<MessageDTO> toggleStar(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(messageService.toggleStar(messageId, user.getId()));
    }

    @GetMapping("/starred")
    public ResponseEntity<List<MessageDTO>> getStarredMessages(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(messageService.getStarredMessages(user.getId()));
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable Long messageId,
            @RequestHeader("Authorization") String authHeader) {
        messageService.deleteMessage(messageId, authHeader);
        return ResponseEntity.noContent().build();
    }
}