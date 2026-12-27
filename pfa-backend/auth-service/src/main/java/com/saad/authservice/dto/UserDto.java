package com.saad.authservice.dto;

import java.time.Instant;

public record UserDto(
        String id,
        String email,
        String name,
        String role,
        boolean actif,
        String provider,
        Instant createdAt
) {}
