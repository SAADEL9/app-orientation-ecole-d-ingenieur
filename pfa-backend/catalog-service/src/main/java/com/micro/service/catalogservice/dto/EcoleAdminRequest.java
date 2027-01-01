package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.StatutEcole;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record EcoleAdminRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nom,

        @NotNull(message = "Le statut est obligatoire")
        StatutEcole statut,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 150, message = "La ville ne doit pas dépasser 150 caractères")
        String ville,

        @Size(max = 100, message = "Le type de concours ne doit pas dépasser 100 caractères")
        String typeConcours,

        @PositiveOrZero(message = "Les frais de scolarité doivent être positifs ou nuls")
        @Max(value = 100_000_000, message = "Les frais de scolarité sont trop élevés")
        Integer fraisScolaire
) {
}
