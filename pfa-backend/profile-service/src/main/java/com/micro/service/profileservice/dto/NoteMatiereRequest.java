package com.micro.service.profileservice.dto;

import com.micro.service.profileservice.catalogue.TypeEvaluation;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Note d'une matière. {@code note} peut être nulle : l'étudiant n'a pas encore
 * passé l'évaluation, la note n'est alors pas enregistrée.
 */
public record NoteMatiereRequest(
        @Size(max = 50) String matiereCode,
        @NotBlank @Size(max = 100) String matiere,
        @DecimalMin("0.00") @DecimalMax("20.00") @Digits(integer = 2, fraction = 2) BigDecimal note,
        @DecimalMin("0.01") @DecimalMax("20.00") @Digits(integer = 2, fraction = 2) BigDecimal noteMax,
        @Min(1) @Max(20) Integer coefficient,
        TypeEvaluation typeEvaluation
) {
    /** Compatibilité avec les anciens clients texte libre. */
    public NoteMatiereRequest(String matiere, BigDecimal note, Integer coefficient) {
        this(null, matiere, note, BigDecimal.valueOf(20), coefficient, null);
    }
}
