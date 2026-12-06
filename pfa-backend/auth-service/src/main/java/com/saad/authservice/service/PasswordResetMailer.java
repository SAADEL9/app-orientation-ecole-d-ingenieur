package com.saad.authservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetMailer {
    private final JavaMailSender mail;
    private final String frontendUrl;
    private final String mailFrom;

    public PasswordResetMailer(JavaMailSender mail,
                               @Value("${app.frontend-url}") String frontendUrl,
                               @Value("${app.mail-from}") String mailFrom) {
        this.mail = mail;
        this.frontendUrl = frontendUrl;
        this.mailFrom = mailFrom;
    }

    @Async
    public void send(String to, String rawToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(to);
        message.setSubject("Réinitialisation de votre mot de passe");
        message.setText("""
                Bonjour,

                Vous avez demandé à réinitialiser votre mot de passe.
                Cliquez sur ce lien pour choisir un nouveau mot de passe :

                %s/reset-password?token=%s

                Ce lien expirera bientôt. Si vous n'êtes pas à l'origine de cette demande, ignorez cet e-mail.
                """.formatted(frontendUrl, rawToken));
        mail.send(message);
    }
}
