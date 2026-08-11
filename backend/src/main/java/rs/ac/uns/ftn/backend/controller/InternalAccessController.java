package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.AuthenticatedUserResolver;
import rs.ac.uns.ftn.backend.service.ConversationService;
import rs.ac.uns.ftn.backend.service.GroupService;

@RestController
@RequestMapping("/api/internal")
@RequiredArgsConstructor
public class InternalAccessController {

    private final GroupService groupService;
    private final ConversationService conversationService;
    private final AuthenticatedUserResolver userResolver;

    @GetMapping("/groups/{groupId}/access")
    public ResponseEntity<Boolean> checkGroupAccess(
            @PathVariable Long groupId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(groupService.isMember(groupId, user.getId()));
    }

    @GetMapping("/conversations/{conversationId}/access")
    public ResponseEntity<Boolean> checkConversationAccess(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userResolver.resolve(userDetails);
        return ResponseEntity.ok(conversationService.isParticipant(conversationId, user.getId()));
    }
}