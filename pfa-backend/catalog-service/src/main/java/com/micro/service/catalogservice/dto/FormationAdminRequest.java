package com.micro.service.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FormationAdminRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nom,

        @Size(max = 100, message = "Le niveau ne doit pas dépasser 100 caractères")
        String niveau,

        @Positive(message = "La durée doit être strictement positive")
        Integer duree,

        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        Boolean alternance
) {
}
