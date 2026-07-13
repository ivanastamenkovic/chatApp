package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.backend.dto.GroupDTO;
import rs.ac.uns.ftn.backend.dto.GroupMessageDTO;
import rs.ac.uns.ftn.backend.dto.ReactionDTO;
import rs.ac.uns.ftn.backend.model.*;
import rs.ac.uns.ftn.backend.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMessageRepository groupMessageRepository;
    private final GroupReactionRepository groupReactionRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${voice-service.base-url}")
    private String voiceServiceBaseUrl;

    public GroupDTO createGroup(Long creatorId, String name, String description,
                                String picture, List<Long> memberIds) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        Group group = new Group();
        group.setName(name);
        group.setDescription(description);
        group.setPicture(picture);
        group.setCreatedAt(LocalDateTime.now());
        group.setInviteCode(UUID.randomUUID().toString());

        final Group savedGroup = groupRepository.save(group);

        GroupMember creatorMember = new GroupMember();
        creatorMember.setGroup(savedGroup);
        creatorMember.setUser(creator);
        creatorMember.setRole(GroupRole.ADMIN);
        creatorMember.setJoinedAt(LocalDateTime.now());
        groupMemberRepository.save(creatorMember);

        for (Long memberId : memberIds) {
            if (memberId.equals(creatorId)) {
                continue;
            }

            userRepository.findById(memberId).ifPresent(user -> {
                GroupMember member = new GroupMember();
                member.setGroup(savedGroup);
                member.setUser(user);
                member.setRole(GroupRole.MEMBER);
                member.setJoinedAt(LocalDateTime.now());
                groupMemberRepository.save(member);
            });
        }

        Group result = groupRepository.findById(savedGroup.getId())
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));

        return GroupDTO.fromGroup(result, creatorId);
    }

    public List<GroupDTO> getMyGroups(Long userId) {
        return groupRepository.findAllByMemberId(userId).stream()
                .map(g -> GroupDTO.fromGroup(g, userId))
                .collect(Collectors.toList());
    }

    public GroupDTO getGroup(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        return GroupDTO.fromGroup(group, userId);
    }

    public List<GroupMessageDTO> getMessages(Long groupId, Long userId) {
        return groupMessageRepository.findByGroupIdOrderBySentAtAsc(groupId).stream()
                .map(msg -> GroupMessageDTO.fromMessage(msg, getReactionDTOs(msg.getId(), userId)))
                .collect(Collectors.toList());
    }

    private List<ReactionDTO> getReactionDTOs(Long messageId, Long userId) {
        List<GroupReaction> reactions = groupReactionRepository.findByMessageId(messageId);

        return reactions.stream()
                .collect(Collectors.groupingBy(GroupReaction::getEmoji))
                .entrySet().stream()
                .map(e -> new ReactionDTO(
                        e.getKey(),
                        e.getValue().size(),
                        e.getValue().stream().anyMatch(r -> r.getUser().getId().equals(userId))
                ))
                .collect(Collectors.toList());
    }

    public GroupMessageDTO sendMessage(Long groupId, Long senderId, String content, Long replyToId,
                                       boolean forwarded, String voiceMessageId, Integer voiceDurationSeconds) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        GroupMessage message = new GroupMessage();
        message.setGroup(group);
        message.setSender(sender);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setSystem(false);
        message.setForwarded(forwarded);
        message.setVoiceMessageId(voiceMessageId);
        message.setVoiceDurationSeconds(voiceDurationSeconds);

        if (replyToId != null) {
            groupMessageRepository.findById(replyToId)
                    .ifPresent(message::setReplyTo);
        }

        group.setLastMessageAt(LocalDateTime.now());
        groupRepository.save(group);

        GroupMessage saved = groupMessageRepository.save(message);
        GroupMessageDTO payload = GroupMessageDTO.fromMessage(saved);

        messagingTemplate.convertAndSend("/topic/group." + groupId, payload);

        return payload;
    }

    public GroupMessageDTO toggleStar(Long messageId, Long userId) {
        GroupMessage message = groupMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));

        assertMember(message.getGroup(), userId);

        message.setStarred(!message.isStarred());
        return GroupMessageDTO.fromMessage(groupMessageRepository.save(message));
    }

    public List<GroupMessageDTO> getStarredMessages(Long userId) {
        return groupMessageRepository.findByStarredTrueAndGroup_Members_UserId(userId).stream()
                .map(GroupMessageDTO::fromMessage)
                .collect(Collectors.toList());
    }

    private void assertMember(Group group, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        if (!groupMemberRepository.existsByGroupAndUser(group, user)) {
            throw new RuntimeException("Niste član ove grupe.");
        }
    }

    public GroupDTO addMember(Long groupId, Long adminId, Long newMemberId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, admin);

        User newMember = userRepository.findById(newMemberId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        if (!groupMemberRepository.existsByGroupAndUser(group, newMember)) {
            GroupMember member = new GroupMember();
            member.setGroup(group);
            member.setUser(newMember);
            member.setRole(GroupRole.MEMBER);
            member.setJoinedAt(LocalDateTime.now());
            groupMemberRepository.save(member);
            groupMemberRepository.flush();
            sendSystemMessage(group, adminId, admin.getFirstName() + " " + admin.getLastName()
                    + " je dodao/la " + newMember.getFirstName() + " " + newMember.getLastName());
        }

        return GroupDTO.fromGroup(groupRepository.findById(groupId).get(), adminId);
    }

    public GroupDTO removeMember(Long groupId, Long adminId, Long memberId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, admin);

        User memberToRemove = userRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        groupMemberRepository.findByGroupAndUser(group, memberToRemove)
                .ifPresent(groupMemberRepository::delete);
        groupMemberRepository.flush();

        sendSystemMessage(group, adminId, admin.getFirstName() + " " + admin.getLastName()
                + " je uklonio/la " + memberToRemove.getFirstName() + " " + memberToRemove.getLastName());

        return GroupDTO.fromGroup(groupRepository.findById(groupId).get(), adminId);
    }

    public GroupDTO setAdmin(Long groupId, Long adminId, Long targetId, boolean makeAdmin) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, admin);

        User target = userRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        groupMemberRepository.findByGroupAndUser(group, target).ifPresent(m -> {
            m.setRole(makeAdmin ? GroupRole.ADMIN : GroupRole.MEMBER);
            groupMemberRepository.save(m);
        });
        groupMemberRepository.flush();

        return GroupDTO.fromGroup(groupRepository.findById(groupId).get(), adminId);
    }

    public GroupDTO updateGroup(Long groupId, Long adminId, String name,
                                String description, String picture) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, admin);

        if (name != null && !name.equals(group.getName())) {
            sendSystemMessage(group, adminId, admin.getFirstName() + " " + admin.getLastName()
                    + " je promenio/la naziv grupe u \"" + name + "\"");
            group.setName(name);
        }
        if (description != null && !description.equals(group.getDescription())) {
            sendSystemMessage(group, adminId, admin.getFirstName() + " " + admin.getLastName()
                    + " je promenio/la opis grupe");
            group.setDescription(description);
        }
        if (picture != null && !picture.equals(group.getPicture())) {
            sendSystemMessage(group, adminId, admin.getFirstName() + " " + admin.getLastName()
                    + " je promenio/la sliku grupe");
            group.setPicture(picture);
        }

        return GroupDTO.fromGroup(groupRepository.save(group), adminId);
    }

    public GroupDTO regenerateInviteCode(Long groupId, Long adminId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, admin);

        group.setInviteCode(UUID.randomUUID().toString());
        return GroupDTO.fromGroup(groupRepository.save(group), adminId);
    }

    public GroupDTO joinByInviteCode(String code, Long userId) {
        Group group = groupRepository.findByInviteCode(code)
                .orElseThrow(() -> new RuntimeException("Nevažeći pozivni link."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        if (!groupMemberRepository.existsByGroupAndUser(group, user)) {
            GroupMember member = new GroupMember();
            member.setGroup(group);
            member.setUser(user);
            member.setRole(GroupRole.MEMBER);
            member.setJoinedAt(LocalDateTime.now());
            groupMemberRepository.save(member);
            sendSystemMessage(group, userId, user.getFirstName() + " " + user.getLastName()
                    + " se pridružio/la grupi");
        }

        return GroupDTO.fromGroup(groupRepository.findById(group.getId()).get(), userId);
    }

    private void assertAdmin(Group group, User user) {
        groupMemberRepository.findByGroupAndUser(group, user)
                .filter(m -> m.getRole() == GroupRole.ADMIN)
                .orElseThrow(() -> new RuntimeException("Nemate administratorska prava."));
    }

    private void sendSystemMessage(Group group, Long senderId, String content) {
        GroupMessage msg = new GroupMessage();
        msg.setGroup(group);
        msg.setContent(content);
        msg.setSentAt(LocalDateTime.now());
        msg.setSystem(true);
        groupMessageRepository.save(msg);
    }

    public boolean isMember(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
        return groupMemberRepository.existsByGroupAndUser(group, user);
    }

    public void deleteMessage(Long messageId, String rawToken) {
        GroupMessage message = groupMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Poruka nije pronađena."));

        if (message.getVoiceMessageId() != null) {
            deleteVoiceFile(message.getVoiceMessageId(), rawToken);
        }

        groupMessageRepository.delete(message);
    }

    private void deleteVoiceFile(String voiceMessageId, String rawToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", rawToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(
                    voiceServiceBaseUrl + "/api/voice/" + voiceMessageId,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );
        } catch (RestClientException e) {
        }
    }

    public void deleteGroup(Long groupId, Long userId, String rawToken) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Grupa nije pronađena."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        assertAdmin(group, user);

        List<GroupMessage> messages = groupMessageRepository.findByGroupIdOrderBySentAtAsc(groupId);
        for (GroupMessage m : messages) {
            if (m.getVoiceMessageId() != null) {
                deleteVoiceFile(m.getVoiceMessageId(), rawToken);
            }
        }

        groupRepository.delete(group);
    }
}