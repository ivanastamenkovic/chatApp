package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.MessageDTO;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.MessageService;
import rs.ac.uns.ftn.backend.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;

    @PostMapping("/send/{conversationId}")
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Long conversationId,
            @RequestBody String content,
            @RequestParam(required = false) Long replyToId,
            @RequestParam(required = false, defaultValue = "false") boolean forwarded,
            @RequestParam(required = false) String voiceMessageId,
            @RequestParam(required = false) Integer voiceDurationSeconds,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        Message message = messageService.sendMessage(
                user.getId(), conversationId, content, replyToId, forwarded, voiceMessageId, voiceDurationSeconds);
        return ResponseEntity.ok(MessageDTO.fromMessage(message, user.getId()));
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        List<Message> messages = messageService.getMessages(conversationId, user.getId());
        List<MessageDTO> dtos = messages.stream()
                .map(m -> MessageDTO.fromMessage(m, user.getId()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/read/{conversationId}")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        messageService.markAsRead(conversationId, user.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread/{conversationId}")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return ResponseEntity.ok(messageService.getUnreadCount(conversationId, user.getId()));
    }

    @PutMapping("/{messageId}/star")
    public ResponseEntity<MessageDTO> toggleStar(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        Message message = messageService.toggleStar(messageId, user.getId());
        return ResponseEntity.ok(MessageDTO.fromMessage(message, user.getId()));
    }

    @GetMapping("/starred")
    public ResponseEntity<List<MessageDTO>> getStarredMessages(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        List<Message> messages = messageService.getStarredMessages(user.getId());
        List<MessageDTO> dtos = messages.stream()
                .map(m -> MessageDTO.fromMessage(m, user.getId()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable Long messageId,
            @RequestHeader("Authorization") String authHeader) {
        messageService.deleteMessage(messageId, authHeader);
        return ResponseEntity.noContent().build();
    }
}