package rs.ac.uns.ftn.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.backend.model.GroupMessage;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GroupMessageRepository extends JpaRepository<GroupMessage, Long> {

    List<GroupMessage> findByGroupIdOrderBySentAtAsc(Long groupId);

    List<GroupMessage> findByGroupIdAndDeletedFalseOrderBySentAtAsc(Long groupId);

    long countBySystemFalseAndSentAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT gm FROM GroupMessage gm JOIN gm.group.members mem WHERE " +
            "gm.starred = true AND gm.deleted = false AND mem.user.id = :userId " +
            "ORDER BY gm.sentAt DESC")
    List<GroupMessage> findStarredByUserId(@Param("userId") Long userId);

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