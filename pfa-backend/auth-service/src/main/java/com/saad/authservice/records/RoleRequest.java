package com.saad.authservice.records;

import com.saad.authservice.entities.Role;
import jakarta.validation.constraints.NotNull;

public record RoleRequest(@NotNull Role role) {}
