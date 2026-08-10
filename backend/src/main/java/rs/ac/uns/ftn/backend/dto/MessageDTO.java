package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.Reaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter @Setter
public class MessageDTO {

    private Long id;
    private String content;
    private LocalDateTime sentAt;
    private String status;
    private UserDTO sender;
    private boolean starred;
    private boolean forwarded;
    private List<ReactionDTO> reactions;
    private ReplyDTO replyTo;
    private String voiceMessageId;
    private Integer voiceDurationSeconds;
    private Long conversationId;

    public static MessageDTO fromMessage(Message message, Long currentUserId) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSentAt(message.getSentAt());
        dto.setStatus(message.getStatus().name());
        dto.setSender(UserDTO.fromUserMinimal(message.getSender()));
        dto.setStarred(message.isStarred());
        dto.setForwarded(message.isForwarded());
        dto.setVoiceMessageId(message.getVoiceMessageId());
        dto.setVoiceDurationSeconds(message.getVoiceDurationSeconds());
        dto.setConversationId(message.getConversation().getId());

        Map<String, List<Reaction>> grouped =
                message.getReactions().stream()
                        .collect(Collectors.groupingBy(r -> r.getEmoji()));

        dto.setReactions(grouped.entrySet().stream()
                .map(e -> new ReactionDTO(
                        e.getKey(),
                        e.getValue().size(),
                        e.getValue().stream().anyMatch(r -> r.getUser().getId().equals(currentUserId))
                ))
                .collect(Collectors.toList()));

        dto.setReplyTo(message.getReplyTo() != null
                ? ReplyDTO.fromMessage(message.getReplyTo())
                : null);

        return dto;
    }
}