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
        message.setSubject("chatApp - Password changed successfully");
        message.setText(
                "Hello, " + username + "!\n\n" +
                        "Your password has been changed successfully.\n" +
                        "If you did not make this change, please contact us immediately.\n\n" +
                        "The chatApp team"
        );
        mailSender.send(message);
    }
}
