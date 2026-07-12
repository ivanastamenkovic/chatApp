
package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.GroupDTO;
import rs.ac.uns.ftn.backend.dto.GroupMessageDTO;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.GroupService;
import rs.ac.uns.ftn.backend.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;
    private final UserService userService;

    private User getUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
    }

    @GetMapping
    public ResponseEntity<List<GroupDTO>> getMyGroups(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.getMyGroups(user.getId()));
    }

    @PostMapping
    public ResponseEntity<GroupDTO> createGroup(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        String name = (String) body.get("name");
        String description = (String) body.get("description");
        String picture = (String) body.get("picture");
        List<Long> memberIds = ((List<?>) body.get("memberIds")).stream()
                .map(id -> Long.valueOf(id.toString()))
                .toList();
        return ResponseEntity.ok(groupService.createGroup(user.getId(), name, description, picture, memberIds));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupDTO> getGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.getGroup(groupId, user.getId()));
    }

    @GetMapping("/{groupId}/messages")
    public ResponseEntity<List<GroupMessageDTO>> getMessages(
            @PathVariable Long groupId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.getMessages(groupId, user.getId()));
    }

    @PostMapping("/{groupId}/messages")
    public ResponseEntity<GroupMessageDTO> sendMessage(
            @PathVariable Long groupId,
            @RequestBody String content,
            @RequestParam(required = false) Long replyToId,
            @RequestParam(required = false, defaultValue = "false") boolean forwarded,
            @RequestParam(required = false) String voiceMessageId,
            @RequestParam(required = false) Integer voiceDurationSeconds,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.sendMessage(
                groupId, user.getId(), content, replyToId, forwarded, voiceMessageId, voiceDurationSeconds));
    }

    @PutMapping("/messages/{messageId}/star")
    public ResponseEntity<GroupMessageDTO> toggleStar(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.toggleStar(messageId, user.getId()));
    }

    @GetMapping("/messages/starred")
    public ResponseEntity<List<GroupMessageDTO>> getStarredMessages(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.getStarredMessages(user.getId()));
    }

    @PostMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<GroupDTO> addMember(
            @PathVariable Long groupId,
            @PathVariable Long memberId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.addMember(groupId, user.getId(), memberId));
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<GroupDTO> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long memberId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.removeMember(groupId, user.getId(), memberId));
    }

    @PutMapping("/{groupId}/members/{memberId}/role")
    public ResponseEntity<GroupDTO> setAdmin(
            @PathVariable Long groupId,
            @PathVariable Long memberId,
            @RequestParam boolean makeAdmin,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.setAdmin(groupId, user.getId(), memberId, makeAdmin));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<GroupDTO> updateGroup(
            @PathVariable Long groupId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.updateGroup(
                groupId, user.getId(),
                body.get("name"), body.get("description"), body.get("picture")));
    }

    @PostMapping("/{groupId}/invite/regenerate")
    public ResponseEntity<GroupDTO> regenerateInviteCode(
            @PathVariable Long groupId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.regenerateInviteCode(groupId, user.getId()));
    }

    @PostMapping("/join/{code}")
    public ResponseEntity<GroupDTO> joinByCode(
            @PathVariable String code,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(groupService.joinByInviteCode(code, user.getId()));
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable Long messageId,
            @RequestHeader("Authorization") String authHeader) {
        groupService.deleteMessage(messageId, authHeader);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(
            @PathVariable Long groupId,
            @RequestHeader("Authorization") String authHeader,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        groupService.deleteGroup(groupId, user.getId(), authHeader);
        return ResponseEntity.noContent().build();
    }
}