package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.Group;
import rs.ac.uns.ftn.backend.model.GroupRole;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter
public class GroupDTO {
    private Long id;
    private String name;
    private String description;
    private String picture;
    private String inviteCode;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private List<GroupMemberDTO> members;
    private GroupRole myRole;

    public static GroupDTO fromGroup(Group group, Long currentUserId) {
        GroupDTO dto = new GroupDTO();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setDescription(group.getDescription());
        dto.setPicture(group.getPicture());
        dto.setInviteCode(group.getInviteCode());
        dto.setCreatedAt(group.getCreatedAt());
        dto.setLastMessageAt(group.getLastMessageAt());
        dto.setMembers(group.getMembers().stream()
                .map(GroupMemberDTO::fromMember)
                .collect(Collectors.toList()));
        dto.setMyRole(group.getMembers().stream()
                .filter(m -> m.getUser().getId().equals(currentUserId))
                .findFirst()
                .map(m -> m.getRole())
                .orElse(null));
        return dto;
    }
}