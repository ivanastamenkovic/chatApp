package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.backend.model.GroupReaction;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupReactionRepository extends JpaRepository<GroupReaction, Long> {
    List<GroupReaction> findByMessageId(Long messageId);
    Optional<GroupReaction> findByMessageIdAndUserIdAndEmoji(Long messageId, Long userId, String emoji);
}