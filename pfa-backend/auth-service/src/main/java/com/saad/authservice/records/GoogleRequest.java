package com.saad.authservice.records;

import jakarta.validation.constraints.NotBlank;

public record GoogleRequest(@NotBlank String idToken) {}

