package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.MessageStatus;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderBySentAtAsc(Long conversationId);

    @Query("SELECT COUNT(m) FROM Message m WHERE " +
            "m.conversation.id = :conversationId AND " +
            "m.sender.id != :userId AND " +
            "m.status != :status")
    Long countUnreadMessages(@Param("conversationId") Long conversationId,
                             @Param("userId") Long userId,
                             @Param("status") MessageStatus status);
}