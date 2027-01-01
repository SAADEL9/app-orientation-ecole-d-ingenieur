package com.micro.service.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FiliereAdminRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nom,

        @NotNull(message = "L'école est obligatoire")
        @Positive(message = "L'identifiant de l'école est invalide")
        Long ecoleId,

        @NotEmpty(message = "Au moins un domaine est obligatoire")
        @Size(max = 11, message = "Trop de domaines pour une filière")
        List<@NotBlank(message = "Un domaine ne peut pas être vide") String> domaines
) {
}
