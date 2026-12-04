package com.saad.authservice.service;

import com.saad.authservice.config.JwtConfig;
import com.saad.authservice.entities.RefreshToken;
import com.saad.authservice.entities.User;
import com.saad.authservice.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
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
import java.util.List;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final RefreshTokenRepository refreshRepo;
    private final long accessMinutes, refreshDays;

    public TokenService(JwtEncoder encoder, RefreshTokenRepository refreshRepo,
                        @Value("${app.access-token-minutes}") long accessMinutes,
                        @Value("${app.refresh-token-days}") long refreshDays) {
        this.encoder = encoder; this.refreshRepo = refreshRepo;
        this.accessMinutes = accessMinutes; this.refreshDays = refreshDays;
    }

    public String accessToken(User u) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("orientation-auth")
                .issuedAt(now).expiresAt(now.plus(accessMinutes, ChronoUnit.MINUTES))
                .subject(u.getId().toString())
                .claim("email", u.getEmail())
                .claim("roles", List.of(u.getRole().name()))
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(JwtConfig.KEY_ID).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Returns the raw token (sent to the client); only its hash is stored. */
    public String newRefreshToken(User u) {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken rt = new RefreshToken();
        rt.setTokenHash(hash(raw)); rt.setUser(u);
        rt.setExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS));
        refreshRepo.save(rt);
        return raw;
    }

    /** Validates and revokes the token (rotation), returning its owner. */
    @Transactional
    public User consume(String raw) {
        RefreshToken rt = refreshRepo.findByTokenHash(hash(raw))
                .filter(t -> !t.isRevoked() && t.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        rt.setRevoked(true);
        return rt.getUser();
    }

    @Transactional
    public void revoke(String raw) {
        refreshRepo.findByTokenHash(hash(raw)).ifPresent(t -> t.setRevoked(true));
    }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
