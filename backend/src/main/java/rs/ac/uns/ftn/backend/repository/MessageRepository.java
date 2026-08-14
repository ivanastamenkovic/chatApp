package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.backend.model.Message;
import rs.ac.uns.ftn.backend.model.MessageStatus;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderBySentAtAsc(Long conversationId);

    List<Message> findByConversationIdAndDeletedFalseOrderBySentAtAsc(Long conversationId);

    long countBySentAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(m) FROM Message m WHERE " +
            "m.conversation.id = :conversationId AND " +
            "m.sender.id != :userId AND " +
            "m.status != :status AND " +
            "m.deleted = false")
    Long countUnreadMessages(@Param("conversationId") Long conversationId,
                             @Param("userId") Long userId,
                             @Param("status") MessageStatus status);

    @Query("SELECT m FROM Message m WHERE m.starred = true AND m.deleted = false AND " +
            "(m.conversation.user1.id = :userId OR m.conversation.user2.id = :userId) " +
            "ORDER BY m.sentAt DESC")
    List<Message> findStarredByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT m.sender.id FROM Message m WHERE " +
            "m.sentAt BETWEEN :start AND :end")
    List<Long> findDistinctSenderIds(@Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    @Query("SELECT m.sender.id, COUNT(m) FROM Message m WHERE " +
            "m.sentAt BETWEEN :start AND :end GROUP BY m.sender.id")
    List<Object[]> countMessagesGroupedBySender(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

    @Query(value = "SELECT date_trunc(:unit, sent_at) AS period, COUNT(*) AS cnt " +
            "FROM messages WHERE sent_at BETWEEN :start AND :end GROUP BY period ORDER BY period",
            nativeQuery = true)
    List<Object[]> countMessagesByPeriod(@Param("unit") String unit,
                                         @Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);
}