package rs.ac.uns.ftn.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.LoginRequest;
import rs.ac.uns.ftn.backend.dto.LoginResponse;
import rs.ac.uns.ftn.backend.dto.RegisterRequest;
import rs.ac.uns.ftn.backend.dto.UserDTO;
import rs.ac.uns.ftn.backend.model.User;
import rs.ac.uns.ftn.backend.security.JwtTokenProvider;
import rs.ac.uns.ftn.backend.service.UserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getPhoneNumber(),
                    request.getProfilePicture()
            );
            return ResponseEntity.ok(UserDTO.fromUser(user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword())
            );

            String token = jwtTokenProvider.generateToken(auth.getName());

            User user = userService.findByUsername(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

            if (user.getStatus().name().equals("BLOCKED") ||
                    user.getStatus().name().equals("BANNED")) {
                return ResponseEntity.status(403).body("Nalog je blokiran.");
            }

            if (user.getStatus().name().equals("PENDING")) {
                return ResponseEntity.status(403)
                        .body("Nalog čeka odobrenje administratora.");
            }

            return ResponseEntity.ok(new LoginResponse(
                    token,
                    user.getUsername(),
                    user.getRole().name(),
                    user.getFirstName(),
                    user.getLastName()
            ));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Pogrešno korisničko ime ili lozinka.");
        }
    }
}