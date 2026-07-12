package rs.ac.uns.ftn.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.backend.model.GroupMember;
import rs.ac.uns.ftn.backend.model.GroupRole;

@Getter @Setter
public class GroupMemberDTO {
    private Long userId;
    private String username;
    private String firstName;
    private String lastName;
    private String profilePicture;
    private GroupRole role;

    public static GroupMemberDTO fromMember(GroupMember member) {
        GroupMemberDTO dto = new GroupMemberDTO();
        dto.setUserId(member.getUser().getId());
        dto.setUsername(member.getUser().getUsername());
        dto.setFirstName(member.getUser().getFirstName());
        dto.setLastName(member.getUser().getLastName());
        dto.setProfilePicture(member.getUser().getProfilePicture());
        dto.setRole(member.getRole());
        return dto;
    }
}