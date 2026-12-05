package com.saad.authservice.service;

import com.saad.authservice.entities.PasswordResetToken;
import com.saad.authservice.entities.User;
import com.saad.authservice.repository.PasswordResetTokenRepository;
import com.saad.authservice.repository.RefreshTokenRepository;
import com.saad.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PasswordResetServiceTest {
    private static final long RESET_MINUTES = 30;
    private static final String INVALID_LINK = "Invalid or expired reset link";

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordResetTokenRepository resetTokens = mock(PasswordResetTokenRepository.class);
    private final RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final PasswordResetMailer mailer = mock(PasswordResetMailer.class);
    private final PasswordResetService service =
            new PasswordResetService(users, resetTokens, refreshTokens, encoder, mailer, RESET_MINUTES);

    private static String sha256Hex(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static User localUser() {
        User u = new User();
        u.setId(UUID.randomUUID());
        u.setEmail("alice@example.com");
        u.setPasswordHash("old-hash");
        return u;
    }

    private static PasswordResetToken token(UUID userId, String hash, Instant expiresAt, boolean used) {
        PasswordResetToken t = new PasswordResetToken();
        t.setUserId(userId);
        t.setTokenHash(hash);
        t.setExpiresAt(expiresAt);
        t.setUsed(used);
        return t;
    }

    @Test
    void forgotPassword_unknownEmail_doesNothing() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        service.requestReset("  MISSING@example.com ");

        verifyNoInteractions(resetTokens, refreshTokens, encoder, mailer);
    }

    @Test
    void forgotPassword_googleOnlyUser_doesNothing() {
        User u = localUser();
        u.setPasswordHash(null);
        when(users.findByEmail(u.getEmail())).thenReturn(Optional.of(u));

        service.requestReset(u.getEmail());

        verifyNoInteractions(resetTokens, refreshTokens, encoder, mailer);
    }

    @Test
    void forgotPassword_existingUser_storesOnlyTheHashAndMailsTheRawToken() {
        User u = localUser();
        when(users.findByEmail(u.getEmail())).thenReturn(Optional.of(u));

        service.requestReset(u.getEmail());

        var saved = org.mockito.ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokens).deleteByUserId(u.getId());
        verify(resetTokens).save(saved.capture());
        var raw = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(mailer).send(eq(u.getEmail()), raw.capture());

        PasswordResetToken t = saved.getValue();
        assertThat(raw.getValue()).isNotBlank();
        assertThat(t.getTokenHash()).hasSize(64).isEqualTo(sha256Hex(raw.getValue()));
        assertThat(t.getTokenHash()).isNotEqualTo(raw.getValue());
        assertThat(t.getUserId()).isEqualTo(u.getId());
        assertThat(t.isUsed()).isFalse();
        assertThat(t.getExpiresAt()).isAfter(Instant.now().plus(RESET_MINUTES - 1, ChronoUnit.MINUTES));
        assertThat(t.getExpiresAt()).isBefore(Instant.now().plus(RESET_MINUTES + 1, ChronoUnit.MINUTES));
    }

    @Test
    void reset_unknownToken_throwsBadRequest() {
        when(resetTokens.findByTokenHash(sha256Hex("unknown"))).thenReturn(Optional.empty());

        assertInvalidLink(() -> service.reset("unknown", "new-password"));
        verifyNoInteractions(users, refreshTokens, encoder);
    }

    @Test
    void reset_expiredToken_throwsBadRequest() {
        PasswordResetToken t = token(UUID.randomUUID(), sha256Hex("expired"),
                Instant.now().minusSeconds(1), false);
        when(resetTokens.findByTokenHash(sha256Hex("expired"))).thenReturn(Optional.of(t));

        assertInvalidLink(() -> service.reset("expired", "new-password"));
        verifyNoInteractions(users, refreshTokens, encoder);
    }

    @Test
    void reset_usedToken_throwsBadRequest() {
        PasswordResetToken t = token(UUID.randomUUID(), sha256Hex("used"),
                Instant.now().plusSeconds(60), true);
        when(resetTokens.findByTokenHash(sha256Hex("used"))).thenReturn(Optional.of(t));

        assertInvalidLink(() -> service.reset("used", "new-password"));
        verifyNoInteractions(users, refreshTokens, encoder);
    }

    @Test
    void reset_validToken_changesPasswordMarksUsedAndInvalidatesRefreshTokens() {
        User u = localUser();
        PasswordResetToken t = token(u.getId(), sha256Hex("valid"),
                Instant.now().plusSeconds(60), false);
        when(resetTokens.findByTokenHash(sha256Hex("valid"))).thenReturn(Optional.of(t));
        when(users.findById(u.getId())).thenReturn(Optional.of(u));
        when(encoder.encode("new-password")).thenReturn("new-hash");

        service.reset("valid", "new-password");

        assertThat(u.getPasswordHash()).isEqualTo("new-hash");
        assertThat(t.isUsed()).isTrue();
        verify(users).save(u);
        verify(resetTokens).save(t);
        verify(refreshTokens).deleteByUser(u);
    }

    private static void assertInvalidLink(org.junit.jupiter.api.function.Executable action) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, action);
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(ex.getReason()).isEqualTo(INVALID_LINK);
    }
}
