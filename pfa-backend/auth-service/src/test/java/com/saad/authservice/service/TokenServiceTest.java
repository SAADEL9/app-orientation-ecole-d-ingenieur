package com.saad.authservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.saad.authservice.config.JwtConfig;
import com.saad.authservice.entities.RefreshToken;
import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import com.saad.authservice.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.server.ResponseStatusException;

class TokenServiceTest {
    private static final long ACCESS_MINUTES = 15;
    private static final long REFRESH_DAYS = 30;

    private static KeyPair rsaKeyPair() throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        return g.generateKeyPair();
    }

    private static JwtEncoder realEncoder(RSAPrivateKey priv, RSAPublicKey pub) {
        RSAKey jwk = new RSAKey.Builder(pub).privateKey(priv)
                .keyID(JwtConfig.KEY_ID).algorithm(JWSAlgorithm.RS256).keyUse(KeyUse.SIGNATURE).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));
    }

    private static String sha256Hex(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Nested
    class AccessTokenTests {
        @Test
        void encodesExpectedClaimsAndExpiresInAccessMinutes() throws Exception {
            var kp = rsaKeyPair();
            User u = new User();
            u.setId(UUID.randomUUID());
            u.setEmail("alice@example.com");
            u.setRole(Role.ADMIN);

            TokenService service = new TokenService(
                    realEncoder((RSAPrivateKey) kp.getPrivate(), (RSAPublicKey) kp.getPublic()),
                    mock(RefreshTokenRepository.class), ACCESS_MINUTES, REFRESH_DAYS);
            String token = service.accessToken(u);

            JwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) kp.getPublic()).build();
            Jwt jwt = decoder.decode(token);

            assertThat(jwt.getSubject()).isEqualTo(u.getId().toString());
            assertThat(jwt.getClaimAsString("iss")).isEqualTo("orientation-auth");
            assertThat(jwt.getClaimAsString("email")).isEqualTo("alice@example.com");
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) jwt.getClaim("roles");
            assertThat(roles).containsExactly("ADMIN");

            java.time.Instant now = java.time.Instant.now();
            assertThat(jwt.getExpiresAt()).isAfter(now);
            assertThat(jwt.getExpiresAt()).isBefore(now.plus(ACCESS_MINUTES + 1, java.time.temporal.ChronoUnit.MINUTES));
        }
    }

    @Nested
    class RefreshTokenTests {
        private final RefreshTokenRepository repo = mock(RefreshTokenRepository.class);
        private final TokenService service = new TokenService(
                mock(JwtEncoder.class), repo, ACCESS_MINUTES, REFRESH_DAYS);

        @Test
        void newRefreshToken_returnsRawAndSavesHashedUnexpiredToken() {
            User u = new User();
            u.setId(UUID.randomUUID());

            String raw = service.newRefreshToken(u);
            assertThat(raw).isNotBlank();

            var captor = org.mockito.ArgumentCaptor.forClass(RefreshToken.class);
            verify(repo).save(captor.capture());
            RefreshToken saved = captor.getValue();
            assertThat(saved.getUser()).isSameAs(u);
            assertThat(saved.isRevoked()).isFalse();
            assertThat(saved.getTokenHash()).isEqualTo(sha256Hex(raw));
            java.time.Instant now = java.time.Instant.now();
            assertThat(saved.getExpiresAt()).isAfter(now.minusSeconds(5));
            assertThat(saved.getExpiresAt()).isBefore(now.plus(REFRESH_DAYS, ChronoUnit.DAYS).plusSeconds(60));

            // round-trip: consuming the raw token must resolve the saved hash
            when(repo.findByTokenHash(saved.getTokenHash())).thenReturn(Optional.of(saved));
            assertThat(service.consume(raw)).isSameAs(u);
            assertThat(saved.isRevoked()).isTrue();
        }

        @Test
        void consume_validToken_returnsUserAndRevokes() {
            User u = new User();
            u.setId(UUID.randomUUID());
            RefreshToken rt = new RefreshToken();
            rt.setUser(u);
            rt.setExpiresAt(java.time.Instant.now().plus(1, ChronoUnit.DAYS));
            when(repo.findByTokenHash(sha256Hex("raw-token"))).thenReturn(Optional.of(rt));

            assertThat(service.consume("raw-token")).isSameAs(u);
            assertThat(rt.isRevoked()).isTrue();
        }

        @Test
        void consume_revokedToken_throwsUnauthorized() {
            RefreshToken rt = new RefreshToken();
            rt.setRevoked(true);
            rt.setExpiresAt(java.time.Instant.now().plus(1, ChronoUnit.DAYS));
            when(repo.findByTokenHash(anyString())).thenReturn(Optional.of(rt));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> service.consume("raw-token"));
            assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        void consume_expiredToken_throwsUnauthorized() {
            RefreshToken rt = new RefreshToken();
            rt.setRevoked(false);
            rt.setExpiresAt(java.time.Instant.now().minusSeconds(1));
            when(repo.findByTokenHash(anyString())).thenReturn(Optional.of(rt));

            assertThrows(ResponseStatusException.class, () -> service.consume("raw-token"));
        }

        @Test
        void consume_unknownToken_throwsUnauthorized() {
            when(repo.findByTokenHash(anyString())).thenReturn(Optional.empty());
            assertThrows(ResponseStatusException.class, () -> service.consume("raw-token"));
        }

        @Test
        void revoke_existingToken_marksRevoked() {
            RefreshToken rt = new RefreshToken();
            rt.setRevoked(false);
            when(repo.findByTokenHash(anyString())).thenReturn(Optional.of(rt));

            service.revoke("raw-token");
            assertThat(rt.isRevoked()).isTrue();
        }

        @Test
        void revoke_unknownToken_isNoOp() {
            when(repo.findByTokenHash(anyString())).thenReturn(Optional.empty());
            service.revoke("raw-token"); // must not throw
        }
    }
}
