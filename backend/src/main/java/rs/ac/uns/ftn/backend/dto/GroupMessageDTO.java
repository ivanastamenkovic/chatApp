package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.GroupMessage;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class GroupMessageDTO {
    private Long id;
    private String content;
    private LocalDateTime sentAt;
    private UserDTO sender;
    private boolean system;
    private boolean starred;
    private boolean forwarded;
    private ReplyDTO replyTo;
    private Long groupId;
    private String groupName;
    private List<ReactionDTO> reactions;
    private String voiceMessageId;
    private Integer voiceDurationSeconds;

    public static GroupMessageDTO fromMessage(GroupMessage msg) {
        GroupMessageDTO dto = new GroupMessageDTO();
        dto.setId(msg.getId());
        dto.setContent(msg.getContent());
        dto.setSentAt(msg.getSentAt());
        dto.setSystem(msg.isSystem());
        dto.setStarred(msg.isStarred());
        dto.setVoiceMessageId(msg.getVoiceMessageId());
        dto.setVoiceDurationSeconds(msg.getVoiceDurationSeconds());
        if (msg.getGroup() != null) {
            dto.setGroupId(msg.getGroup().getId());
            dto.setGroupName(msg.getGroup().getName());
        }
        dto.setForwarded(msg.isForwarded());
        if (msg.getSender() != null) {
            dto.setSender(UserDTO.fromUserMinimal(msg.getSender()));
        }
        if (msg.getReplyTo() != null) {
            dto.setReplyTo(new ReplyDTO(
                    msg.getReplyTo().getId(),
                    msg.getReplyTo().getContent(),
                    msg.getReplyTo().getSender().getFirstName(),
                    msg.getReplyTo().getSender().getLastName()
            ));
        }
        return dto;
    }

    public static GroupMessageDTO fromMessage(GroupMessage msg, List<ReactionDTO> reactions) {
        GroupMessageDTO dto = fromMessage(msg);
        dto.setReactions(reactions);
        return dto;
    }
}