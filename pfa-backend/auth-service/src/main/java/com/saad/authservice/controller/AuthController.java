package com.saad.authservice.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.saad.authservice.entities.Provider;
import com.saad.authservice.entities.User;
import com.saad.authservice.repository.UserRepository;
import com.saad.authservice.service.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

record RegisterRequest(@Email @NotBlank String email,
                       @NotBlank @Size(min = 8, max = 72) String password,
                       @NotBlank String name) {}
record LoginRequest(@NotBlank String email, @NotBlank String password) {}
record GoogleRequest(@NotBlank String idToken) {}
record GoogleConfig(String clientId, boolean enabled) {}
record UserDto(String id, String email, String name, String role) {}
record AuthResponse(String accessToken, UserDto user) {}

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final String COOKIE = "refresh_token";

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final GoogleIdTokenVerifier verifier;
    private final String googleClientId;
    private final long refreshDays;
    private final boolean cookieSecure;

    public AuthController(UserRepository users, PasswordEncoder encoder, TokenService tokens,
                          @Value("${app.google-client-id}") String clientId,
                          @Value("${app.refresh-token-days}") long refreshDays,
                          @Value("${app.cookie-secure}") boolean cookieSecure) {
        this.users = users; this.encoder = encoder; this.tokens = tokens;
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
        return respond(u);
    }

    @GetMapping("/config")
    public GoogleConfig config() {
        return new GoogleConfig(googleClientId, !googleClientId.startsWith("changeme"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@CookieValue(name = COOKIE, required = false) String raw) {
        if (raw == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return respond(tokens.consume(raw));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String raw) {
        if (raw != null) tokens.revoke(raw);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", 0).toString()).build();
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal Jwt jwt) {
        User u = users.findById(UUID.fromString(jwt.getSubject())).orElseThrow();
        return dto(u);
    }

    private ResponseEntity<AuthResponse> respond(User u) {
        String refresh = tokens.newRefreshToken(u);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(refresh, Duration.ofDays(refreshDays).toSeconds()).toString())
                .body(new AuthResponse(tokens.accessToken(u), dto(u)));
    }

    private ResponseCookie cookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true).secure(cookieSecure).sameSite("Lax")
                .path("/api/auth")                 // path as seen by the browser (through the gateway)
                .maxAge(maxAgeSeconds).build();
    }

    private static UserDto dto(User u) {
        return new UserDto(u.getId().toString(), u.getEmail(), u.getName(), u.getRole().name());
    }
}
