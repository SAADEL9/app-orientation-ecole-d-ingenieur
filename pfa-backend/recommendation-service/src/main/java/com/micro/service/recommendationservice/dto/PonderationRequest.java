package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corps de {@code PUT /recommendation/ponderation} : cinq poids entiers 0–100.
 * L'identité du compte vient du jeton, jamais du corps.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PonderationRequest(

        @NotNull(message = "Le poids académique est obligatoire")
        @Min(value = 0, message = "Le poids académique doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le poids académique doit être compris entre 0 et 100")
        Integer academique,

        @NotNull(message = "Le poids domaine est obligatoire")
        @Min(value = 0, message = "Le poids domaine doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le poids domaine doit être compris entre 0 et 100")
        Integer domaine,

        @NotNull(message = "Le poids contraintes est obligatoire")
        @Min(value = 0, message = "Le poids contraintes doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le poids contraintes doit être compris entre 0 et 100")
        Integer contraintes,

        @NotNull(message = "Le poids objectifs est obligatoire")
        @Min(value = 0, message = "Le poids objectifs doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le poids objectifs doit être compris entre 0 et 100")
        Integer objectifs,

        @NotNull(message = "Le poids alternance est obligatoire")
        @Min(value = 0, message = "Le poids alternance doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le poids alternance doit être compris entre 0 et 100")
        Integer alternance
) {
}
