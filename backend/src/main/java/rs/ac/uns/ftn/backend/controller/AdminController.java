package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.UserDTO;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    @GetMapping("/pending")
    public ResponseEntity<List<UserDTO>> getPendingUsers() {
        List<UserDTO> users = userService.getPendingUsers()
                .stream()
                .map(UserDTO::fromUser)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/approve/{userId}")
    public ResponseEntity<UserDTO> approveUser(@PathVariable Long userId) {
        User user = userService.approveUser(userId);
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    @DeleteMapping("/reject/{userId}")
    public ResponseEntity<String> rejectUser(@PathVariable Long userId) {
        userService.rejectUser(userId);
        return ResponseEntity.ok("User has been rejected and deleted.");
    }

    @PutMapping("/block/{userId}")
    public ResponseEntity<UserDTO> blockUser(@PathVariable Long userId,
                                             @RequestParam String reason) {
        User user = userService.blockUser(userId, reason);
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    @GetMapping("/blocked")
    public ResponseEntity<List<UserDTO>> getBlockedUsers() {
        List<UserDTO> users = userService.getBlockedUsers()
                .stream()
                .map(UserDTO::fromUser)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/unblock/{userId}")
    public ResponseEntity<UserDTO> unblockUser(@PathVariable Long userId) {
        User user = userService.unblockUser(userId);
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    @GetMapping("/active")
    public ResponseEntity<List<UserDTO>> getActiveUsers() {
        List<UserDTO> users = userService.getActiveUsers()
                .stream()
                .map(UserDTO::fromUser)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }
}