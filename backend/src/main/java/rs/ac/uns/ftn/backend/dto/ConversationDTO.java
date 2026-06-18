package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import rs.ac.uns.ftn.backend.model.User;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ConversationDTO {
    private Long id;
    private User user1;
    private User user2;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private Long unreadCount;
}