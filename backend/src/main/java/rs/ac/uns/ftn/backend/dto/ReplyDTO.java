package rs.ac.uns.ftn.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import rs.ac.uns.ftn.backend.model.GroupMessage;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.User;

@Getter
@AllArgsConstructor
public class ReplyDTO {
    private Long id;
    private String content;
    private String senderFirstName;
    private String senderLastName;

    public static ReplyDTO fromMessage(Message message) {
        if (message.isDeleted()) {
            return deletedPlaceholder(message.getId(), message.getSender());
        }
        return new ReplyDTO(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName(),
                message.getSender().getLastName()
        );
    }

    public static ReplyDTO fromMessage(GroupMessage message) {
        if (message.isDeleted()) {
            return deletedPlaceholder(message.getId(), message.getSender());
        }
        return new ReplyDTO(
                message.getId(),
                message.getContent(),
                message.getSender().getFirstName(),
                message.getSender().getLastName()
        );
    }

    private static ReplyDTO deletedPlaceholder(Long id, User sender) {
        String firstName = sender != null ? sender.getFirstName() : "";
        String lastName = sender != null ? sender.getLastName() : "";
        return new ReplyDTO(id, "Poruka je obrisana", firstName, lastName);
    }
}