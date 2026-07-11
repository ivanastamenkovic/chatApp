package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.backend.model.GroupMessage;

import java.time.LocalDateTime;
import java.util.List;

public interface GroupMessageRepository extends JpaRepository<GroupMessage, Long> {
    List<GroupMessage> findByGroupIdOrderBySentAtAsc(Long groupId);
    List<GroupMessage> findByStarredTrueAndGroup_Members_UserId(Long userId);
    long countBySystemFalseAndSentAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT DISTINCT gm.sender.id FROM GroupMessage gm WHERE " +
            "gm.system = false AND " +
            "gm.sentAt BETWEEN :start AND :end AND " +
            "gm.sender IS NOT NULL")
    List<Long> findDistinctSenderIds(@Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    @Query("SELECT gm.sender.id, COUNT(gm) FROM GroupMessage gm WHERE " +
            "gm.system = false AND gm.sentAt BETWEEN :start AND :end AND " +
            "gm.sender IS NOT NULL GROUP BY gm.sender.id")
    List<Object[]> countMessagesGroupedBySender(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

    @Query("SELECT gm.group.id, COUNT(gm) FROM GroupMessage gm WHERE " +
            "gm.system = false AND gm.sentAt BETWEEN :start AND :end GROUP BY gm.group.id")
    List<Object[]> countMessagesGroupedByGroup(@Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);

    @Query(value = "SELECT date_trunc(:unit, sent_at) AS period, COUNT(*) AS cnt " +
            "FROM group_messages WHERE system = false AND sent_at BETWEEN :start AND :end GROUP BY period ORDER BY period",
            nativeQuery = true)
    List<Object[]> countMessagesByPeriod(@Param("unit") String unit,
                                         @Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);
}