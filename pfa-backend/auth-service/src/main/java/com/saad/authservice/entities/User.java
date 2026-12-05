package com.saad.authservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "users")
@AllArgsConstructor @NoArgsConstructor @Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(unique = true, nullable = false) private String email;
    private String passwordHash;                       // null for Google-only users
    private String name;
    @Enumerated(EnumType.STRING) private Provider provider;
    @Enumerated(EnumType.STRING) private Role role = Role.STUDENT;
    private Instant createdAt = Instant.now();
}

