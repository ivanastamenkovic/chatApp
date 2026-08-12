package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.Conversation;

import java.time.LocalDateTime;

@Getter @Setter
public class ConversationDTO {
    private Long id;
    private UserDTO user1;
    private UserDTO user2;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private Long unreadCount;

    public static ConversationDTO fromConversation(Conversation conversation, Long unreadCount) {
        ConversationDTO dto = new ConversationDTO();
        dto.setId(conversation.getId());
        dto.setUser1(UserDTO.fromUserPublicProfile(conversation.getUser1()));
        dto.setUser2(UserDTO.fromUserPublicProfile(conversation.getUser2()));
        dto.setCreatedAt(conversation.getCreatedAt());
        dto.setLastMessageAt(conversation.getLastMessageAt());
        dto.setUnreadCount(unreadCount);
        return dto;
    }
}