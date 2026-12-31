package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.User;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserDTO {

    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String profilePicture;
    private String about;
    private String role;
    private String status;
    private String blockReason;
    private LocalDateTime blockedAt;
    private LocalDateTime lastActivity;

    public static UserDTO fromUser(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setAbout(user.getAbout());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        dto.setBlockReason(user.getBlockReason());
        dto.setBlockedAt(user.getBlockedAt());
        dto.setLastActivity(user.getLastActivity());
        return dto;
    }

    public static UserDTO fromUserPublicProfile(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setAbout(user.getAbout());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        dto.setLastActivity(user.getLastActivity());
        // excludes email, phoneNumber, blockReason, blockedAt
        return dto;
    }

    public static UserDTO fromUserMinimal(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        // excludes profilePicture, about, lastActivity, email, phoneNumber, blockReason, blockedAt
        return dto;
    }
}