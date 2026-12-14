package com.micro.service.profileservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StudentProfileRequest(
        // Champ accepté temporairement pour les anciens clients; le niveau est fixé à Bac.
        @Size(max = 100) String niveauEtudes,
        @NotBlank @Size(max = 150) String typeBacOuDiplome,
        @NotBlank @Size(max = 100) String ville,
        @Min(1950) @Max(2100) Integer anneeBac,
        @Size(max = 50) String mentionBac,
        @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal moyenneBac,
        @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal moyenneExamenRegional,
        @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal moyenneExamenNational
) {
}
