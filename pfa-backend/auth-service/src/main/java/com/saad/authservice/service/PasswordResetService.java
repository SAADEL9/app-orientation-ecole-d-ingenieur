package com.saad.authservice.service;

import com.saad.authservice.entities.PasswordResetToken;
import com.saad.authservice.entities.User;
import com.saad.authservice.repository.PasswordResetTokenRepository;
import com.saad.authservice.repository.RefreshTokenRepository;
import com.saad.authservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {
    private static final String INVALID_LINK = "Invalid or expired reset link";

    private final UserRepository users;
    private final PasswordResetTokenRepository resetTokens;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final PasswordResetMailer mailer;
    private final long resetTokenMinutes;

    public PasswordResetService(UserRepository users, PasswordResetTokenRepository resetTokens,
                                RefreshTokenRepository refreshTokens, PasswordEncoder encoder,
                                PasswordResetMailer mailer,
                                @Value("${app.reset-token-minutes}") long resetTokenMinutes) {
        this.users = users; this.resetTokens = resetTokens; this.refreshTokens = refreshTokens;
        this.encoder = encoder; this.mailer = mailer; this.resetTokenMinutes = resetTokenMinutes;
    }

    /** Generic on purpose: unknown and Google-only accounts are handled exactly like a sent email. */
    @Transactional
    public void requestReset(String email) {
        users.findByEmail(email.toLowerCase().trim())
                .filter(u -> u.getPasswordHash() != null)   // Google-only users keep using Google
                .ifPresent(u -> {
                    resetTokens.deleteByUserId(u.getId());
                    String raw = newToken();
                    PasswordResetToken t = new PasswordResetToken();
                    t.setTokenHash(hash(raw));
                    t.setUserId(u.getId());
                    t.setExpiresAt(Instant.now().plus(resetTokenMinutes, ChronoUnit.MINUTES));
                    resetTokens.save(t);
                    mailer.send(u.getEmail(), raw);
                });
    }

    @Transactional
    public void reset(String rawToken, String newPassword) {
        PasswordResetToken t = resetTokens.findByTokenHash(hash(rawToken))
                .filter(x -> !x.isUsed() && x.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(PasswordResetService::invalidLink);
        User u = users.findById(t.getUserId()).orElseThrow(PasswordResetService::invalidLink);

        u.setPasswordHash(encoder.encode(newPassword));
        t.setUsed(true);
        users.save(u);
        resetTokens.save(t);
        refreshTokens.deleteByUser(u);
    }

    private static ResponseStatusException invalidLink() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_LINK);
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
