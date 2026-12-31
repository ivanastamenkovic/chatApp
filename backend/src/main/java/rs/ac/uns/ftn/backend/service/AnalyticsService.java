package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import rs.ac.uns.ftn.backend.dto.AnalyticsSummaryDTO;
import rs.ac.uns.ftn.backend.dto.TimeSeriesPointDTO;
import rs.ac.uns.ftn.backend.dto.TopGroupDTO;
import rs.ac.uns.ftn.backend.dto.TopUserDTO;
import rs.ac.uns.ftn.backend.model.AnalyticsGranularity;
import rs.ac.uns.ftn.backend.model.Group;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.repository.GroupMessageRepository;
import rs.ac.uns.ftn.backend.repository.GroupRepository;
import rs.ac.uns.ftn.backend.repository.MessageRepository;
import rs.ac.uns.ftn.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final int TOP_LIST_SIZE = 10;

    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final GroupMessageRepository groupMessageRepository;
    private final GroupRepository groupRepository;

    public AnalyticsSummaryDTO getAnalytics(LocalDateTime start, LocalDateTime end, AnalyticsGranularity granularity) {
        long totalUsers = userRepository.countByCreatedAtBetween(start, end);
        long totalGroups = groupRepository.countByCreatedAtBetween(start, end);

        long directMessages = messageRepository.countBySentAtBetween(start, end);
        long groupMessages = groupMessageRepository.countBySystemFalseAndSentAtBetween(start, end);
        long totalMessages = directMessages + groupMessages;

        long activeUsers = countActiveUsers(start, end);

        List<TopUserDTO> topUsers = getTopUsers(start, end);
        List<TopGroupDTO> topGroups = getTopGroups(start, end);
        List<TimeSeriesPointDTO> timeSeries = getTimeSeries(start, end, granularity);

        return new AnalyticsSummaryDTO(totalUsers, activeUsers, totalMessages, totalGroups, topUsers, topGroups, timeSeries);
    }

    private long countActiveUsers(LocalDateTime start, LocalDateTime end) {
        Set<Long> activeIds = new HashSet<>();
        activeIds.addAll(messageRepository.findDistinctSenderIds(start, end));
        activeIds.addAll(groupMessageRepository.findDistinctSenderIds(start, end));
        return activeIds.size();
    }

    private List<TopUserDTO> getTopUsers(LocalDateTime start, LocalDateTime end) {
        Map<Long, Long> counts = new HashMap<>();
        mergeCounts(counts, messageRepository.countMessagesGroupedBySender(start, end));
        mergeCounts(counts, groupMessageRepository.countMessagesGroupedBySender(start, end));

        List<Map.Entry<Long, Long>> sorted = counts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(TOP_LIST_SIZE)
                .collect(Collectors.toList());

        Map<Long, User> users = userRepository.findAllById(
                sorted.stream().map(Map.Entry::getKey).collect(Collectors.toList())
        ).stream().collect(Collectors.toMap(User::getId, u -> u));

        List<TopUserDTO> result = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : sorted) {
            User u = users.get(entry.getKey());
            if (u == null) continue;
            result.add(new TopUserDTO(u.getId(), u.getUsername(), u.getFirstName(), u.getLastName(), u.getProfilePicture(), entry.getValue()));
        }
        return result;
    }

    private List<TopGroupDTO> getTopGroups(LocalDateTime start, LocalDateTime end) {
        List<Map.Entry<Long, Long>> sorted = groupMessageRepository.countMessagesGroupedByGroup(start, end).stream()
                .map(r -> Map.entry((Long) r[0], (Long) r[1]))
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(TOP_LIST_SIZE)
                .collect(Collectors.toList());

        Map<Long, Group> groups = groupRepository.findAllById(
                sorted.stream().map(Map.Entry::getKey).collect(Collectors.toList())
        ).stream().collect(Collectors.toMap(Group::getId, g -> g));

        List<TopGroupDTO> result = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : sorted) {
            Group g = groups.get(entry.getKey());
            if (g == null) continue;
            result.add(new TopGroupDTO(g.getId(), g.getName(), g.getPicture(), entry.getValue()));
        }
        return result;
    }

    private List<TimeSeriesPointDTO> getTimeSeries(LocalDateTime start, LocalDateTime end, AnalyticsGranularity granularity) {
        String unit = granularity.name().toLowerCase();

        Map<LocalDateTime, Long> merged = new TreeMap<>();
        addPeriodCounts(merged, messageRepository.countMessagesByPeriod(unit, start, end));
        addPeriodCounts(merged, groupMessageRepository.countMessagesByPeriod(unit, start, end));

        DateTimeFormatter formatter = formatterFor(granularity);

        return merged.entrySet().stream()
                .map(e -> new TimeSeriesPointDTO(e.getKey().format(formatter), e.getValue()))
                .collect(Collectors.toList());
    }

    private void mergeCounts(Map<Long, Long> target, List<Object[]> rows) {
        for (Object[] row : rows) {
            Long id = (Long) row[0];
            Long count = (Long) row[1];
            if (id == null) continue;
            target.merge(id, count, Long::sum);
        }
    }

    private void addPeriodCounts(Map<LocalDateTime, Long> target, List<Object[]> rows) {
        for (Object[] row : rows) {
            LocalDateTime period = toLocalDateTime(row[0]);
            Long count = (Long) row[1];
            target.merge(period, count, Long::sum);
        }
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        } else if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        throw new IllegalStateException("Unexpected type for period: " + value.getClass());
    }

    private DateTimeFormatter formatterFor(AnalyticsGranularity granularity) {
        return switch (granularity) {
            case DAY, WEEK -> DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
            case MONTH -> DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
            case YEAR -> DateTimeFormatter.ofPattern("yyyy", Locale.ENGLISH);
        };
    }
}