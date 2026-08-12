package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.backend.dto.ChangePasswordRequest;
import rs.ac.uns.ftn.backend.dto.UpdateProfileRequest;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.model.UserRole;
import rs.ac.uns.ftn.backend.model.UserStatus;
import rs.ac.uns.ftn.backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public User register(String username, String password, String firstName,
                         String lastName, String email, String phoneNumber,
                         String profilePicture) {

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Korisničko ime već postoji.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email već postoji.");
        }
        if (phoneNumber != null && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new RuntimeException("Broj telefona već postoji.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setProfilePicture(profilePicture);
        user.setRole(UserRole.USER);
        user.setStatus(UserStatus.PENDING);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public List<User> searchUsers(String query) {
        return userRepository.searchUsers(query);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getPendingUsers() {
        return userRepository.findByStatus(UserStatus.PENDING);
    }

    public List<User> getActiveUsers() {
        return userRepository.findByStatus(UserStatus.ACTIVE);
    }

    public User approveUser(Long userId) {
        User user = getUserOrThrow(userId);
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    public void rejectUser(Long userId) {
        User user = getUserOrThrow(userId);
        userRepository.delete(user);
    }

    public User blockUser(Long userId, String reason) {
        User user = getUserOrThrow(userId);
        user.setPreviousStatus(user.getStatus());
        user.setStatus(UserStatus.BLOCKED);
        user.setBlockReason(reason);
        user.setBlockedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User unblockUser(Long userId) {
        User user = getUserOrThrow(userId);
        UserStatus restore = user.getPreviousStatus() != null
                ? user.getPreviousStatus()
                : UserStatus.ACTIVE;
        user.setStatus(restore);
        user.setBlockReason(null);
        user.setBlockedAt(null);
        user.setPreviousStatus(null);
        return userRepository.save(user);
    }

    public List<User> getBlockedUsers() {
        return userRepository.findByStatus(UserStatus.BLOCKED);
    }

    public void updateLastActivity(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastActivity(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    public User updateProfile(String username, UpdateProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getProfilePicture() != null) user.setProfilePicture(request.getProfilePicture());
        if (request.getAbout() != null) user.setAbout(request.getAbout());

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email već postoji.");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(user.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new RuntimeException("Broj telefona već postoji.");
            }
            user.setPhoneNumber(request.getPhoneNumber());
        }

        return userRepository.save(user);
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Trenutna lozinka nije ispravna.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Nove lozinke se ne poklapaju.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        try {
            emailService.sendPasswordChangedEmail(user.getEmail(), user.getUsername());
        } catch (Exception e) {
            log.warn("Slanje email obaveštenja o promeni lozinke nije uspelo za korisnika {}: {}",
                    username, e.getMessage());
        }
    }

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));
    }
}