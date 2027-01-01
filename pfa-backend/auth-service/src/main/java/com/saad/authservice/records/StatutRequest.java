package com.saad.authservice.records;

import jakarta.validation.constraints.NotNull;

public record StatutRequest(@NotNull(message = "Le statut actif est obligatoire") Boolean actif) {}
