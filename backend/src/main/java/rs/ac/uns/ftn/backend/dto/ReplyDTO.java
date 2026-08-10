package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import rs.ac.uns.ftn.backend.model.GroupMessage;
import rs.ac.uns.ftn.backend.model.Message;

@Getter @AllArgsConstructor
public class ReplyDTO {
    private Long id;
    private String content;
    private String senderFirstName;
    private String senderLastName;

    public static ReplyDTO fromMessage(Message message) {
        return new ReplyDTO(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName(),
                message.getSender().getLastName()
        );
    }

    public static ReplyDTO fromMessage(GroupMessage message) {
        return new ReplyDTO(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName(),
                message.getSender().getLastName()
        );
    }
}