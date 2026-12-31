package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendPasswordChangedEmail(String to, String username) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("chatApp - Lozinka uspešno promenjena");
        message.setText(
                "Pozdrav, " + username + "!\n\n" +
                        "Vaša lozinka je uspešno promenjena.\n" +
                        "Ako niste vi izvršili ovu promenu, kontaktirajte nas odmah.\n\n" +
                        "chatApp tim"
        );
        mailSender.send(message);
    }
}
