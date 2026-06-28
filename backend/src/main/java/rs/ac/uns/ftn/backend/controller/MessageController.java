package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.MessageService;
import rs.ac.uns.ftn.backend.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;

    @PostMapping("/send/{conversationId}")
    public ResponseEntity<Message> sendMessage(
            @PathVariable Long conversationId,
            @RequestBody String content,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        Message message = messageService.sendMessage(user.getId(), conversationId, content);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<List<Message>> getMessages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return ResponseEntity.ok(messageService.getMessages(conversationId, user.getId()));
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
    public ResponseEntity<Message> toggleStar(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return ResponseEntity.ok(messageService.toggleStar(messageId, user.getId()));
    }

    @GetMapping("/starred")
    public ResponseEntity<List<Message>> getStarredMessages(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return ResponseEntity.ok(messageService.getStarredMessages(user.getId()));
    }
}