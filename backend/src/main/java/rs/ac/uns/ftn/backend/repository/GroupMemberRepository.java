package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.backend.model.Group;
import rs.ac.uns.ftn.backend.model.GroupMember;
import rs.ac.uns.ftn.backend.model.User;
import java.util.Optional;
import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    Optional<GroupMember> findByGroupAndUser(Group group, User user);
    List<GroupMember> findByGroup(Group group);
    boolean existsByGroupAndUser(Group group, User user);
}