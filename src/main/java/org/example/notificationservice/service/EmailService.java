package org.example.notificationservice.service;



import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import org.example.notificationservice.exception.EmailSendException;

import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendEmail(String to, String subject, String body) {
        validateEmailParams(to, subject, body);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Email uğurla göndərildi → {}", to);

        } catch (MailAuthenticationException e) {
            log.error("Email autentifikasiya xətası: {}", e.getMessage());
            throw new EmailSendException("Mail server autentifikasiyası uğursuz oldu: " + e.getMessage());
        } catch (MailSendException e) {
            log.error("Email göndərmə xətası → {}: {}", to, e.getMessage());
            throw new EmailSendException("Email göndərilə bilmədi (" + to + "): " + e.getMessage());
        } catch (Exception e) {
            log.error("Gözlənilməz email xətası → {}: {}", to, e.getMessage());
            throw new EmailSendException("Gözlənilməz xəta baş verdi: " + e.getMessage());
        }
    }

    private void validateEmailParams(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new EmailSendException("Alıcı email ünvanı boş ola bilməz.");
        }
        if (!to.contains("@")) {
            throw new EmailSendException("Alıcı email ünvanı yanlış formatdadır: " + to);
        }
        if (subject == null || subject.isBlank()) {
            throw new EmailSendException("Email mövzusu boş ola bilməz.");
        }
        if (body == null || body.isBlank()) {
            throw new EmailSendException("Email məzmunu boş ola bilməz.");
        }
    }
}