package com.saad.authservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "password_reset_tokens")
@AllArgsConstructor @NoArgsConstructor @Data
public class PasswordResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(unique = true, nullable = false, length = 64) private String tokenHash;
    private UUID userId;
    private Instant expiresAt;
    private boolean used;
}
