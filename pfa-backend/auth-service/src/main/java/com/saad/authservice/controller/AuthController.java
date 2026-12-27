package com.saad.authservice.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.saad.authservice.dto.UserDto;
import com.saad.authservice.dto.UserMapper;
import com.saad.authservice.entities.Provider;
import com.saad.authservice.entities.User;
import com.saad.authservice.exception.ErreurMetierException;
import com.saad.authservice.records.*;
import com.saad.authservice.repository.UserRepository;
import com.saad.authservice.service.PasswordResetService;
import com.saad.authservice.service.TokenService;
import com.saad.authservice.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final String COOKIE = "refresh_token";

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final PasswordResetService passwordReset;
    private final UserAdminService userAdmin;
    private final GoogleIdTokenVerifier verifier;
    private final String googleClientId;
    private final long refreshDays;
    private final boolean cookieSecure;

    public AuthController(UserRepository users, PasswordEncoder encoder, TokenService tokens,
                          PasswordResetService passwordReset, UserAdminService userAdmin,
                          @Value("${app.google-client-id}") String clientId,
                          @Value("${app.refresh-token-days}") long refreshDays,
                          @Value("${app.cookie-secure}") boolean cookieSecure) {
        this.users = users; this.encoder = encoder; this.tokens = tokens;
        this.passwordReset = passwordReset;
        this.userAdmin = userAdmin;
        this.googleClientId = clientId;
        this.refreshDays = refreshDays; this.cookieSecure = cookieSecure;
        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(List.of(clientId)).build();
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest r) {
        String email = r.email().toLowerCase().trim();
        if (users.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        User u = new User();
        u.setEmail(email); u.setName(r.name());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setProvider(Provider.LOCAL);
        return respond(users.save(u));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email().toLowerCase().trim())
                .filter(x -> x.getPasswordHash() != null && encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bad credentials"));
        userAdmin.verifierActif(u);
        return respond(u);
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> google(@Valid @RequestBody GoogleRequest r) throws Exception {
        GoogleIdToken token = verifier.verify(r.idToken());
        if (token == null || !Boolean.TRUE.equals(token.getPayload().getEmailVerified()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");

        String email = token.getPayload().getEmail().toLowerCase();
        String name = (String) token.getPayload().get("name");
        User u = users.findByEmail(email).orElseGet(() -> {
            User n = new User();
            n.setEmail(email); n.setName(name); n.setProvider(Provider.GOOGLE);
            return users.save(n);
        });
        userAdmin.verifierActif(u);
        return respond(u);
    }

    @GetMapping("/config")
    public GoogleConfig config() {
        return new GoogleConfig(googleClientId, !googleClientId.startsWith("changeme"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@CookieValue(name = COOKIE, required = false) String raw) {
        if (raw == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        User u = tokens.consume(raw);
        userAdmin.verifierActif(u);
        return respond(u);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String raw) {
        if (raw != null) tokens.revoke(raw);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", 0).toString()).build();
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest r) {
        passwordReset.requestReset(r.email());
        return new MessageResponse("Si un compte correspond à cette adresse, un e-mail de réinitialisation a été envoyé.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest r) {
        try {
            passwordReset.reset(r.token(), r.newPassword());
            return ResponseEntity.ok(new MessageResponse("Mot de passe réinitialisé."));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(new MessageResponse(e.getReason()));
        }
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal Jwt jwt) {
        User u = users.findById(UUID.fromString(jwt.getSubject())).orElseThrow();
        return UserMapper.versDto(u);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserDto> users(@RequestParam(required = false) String recherche,
                               @RequestParam(required = false) String role,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        return userAdmin.lister(recherche, role, page, size);
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto user(@PathVariable UUID id) {
        return userAdmin.detail(id);
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto setRole(@PathVariable UUID id, @Valid @RequestBody RoleRequest r,
                           @AuthenticationPrincipal Jwt jwt) {
        return userAdmin.changerRole(id, r.role(), acteurId(jwt));
    }

    @PatchMapping("/users/{id}/statut")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto setStatut(@PathVariable UUID id, @Valid @RequestBody StatutRequest r,
                             @AuthenticationPrincipal Jwt jwt) {
        return userAdmin.changerStatut(id, Boolean.TRUE.equals(r.actif()), acteurId(jwt));
    }

    private ResponseEntity<AuthResponse> respond(User u) {
        String refresh = tokens.newRefreshToken(u);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(refresh, Duration.ofDays(refreshDays).toSeconds()).toString())
                .body(new AuthResponse(tokens.accessToken(u), UserMapper.versDto(u)));
    }

    private ResponseCookie cookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true).secure(cookieSecure).sameSite("Lax")
                .path("/api/auth")                 // path as seen by the browser (through the gateway)
                .maxAge(maxAgeSeconds).build();
    }

    private static UUID acteurId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "IDENTIFIANT_INVALIDE",
                    "Identifiant de l'acteur invalide.");
        }
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException exception) {
            throw new ErreurMetierException(HttpStatus.BAD_REQUEST, "IDENTIFIANT_INVALIDE",
                    "Identifiant de l'acteur invalide.");
        }
    }
}
