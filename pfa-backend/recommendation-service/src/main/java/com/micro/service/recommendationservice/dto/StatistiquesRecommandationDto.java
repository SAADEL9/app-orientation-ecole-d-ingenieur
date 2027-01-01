package com.micro.service.recommendationservice.dto;

import java.time.Instant;

/**
 * Compteurs agrégés de l'activité questionnaire et des pondérations
 * personnalisées (US34). Aucune donnée personnelle ni détail de réponse.
 */
public record StatistiquesRecommandationDto(
        long totalSoumissions,
        long utilisateursAyantSoumis,
        long soumissions7Jours,
        long soumissions30Jours,
        long ponderationsPersonnalisees,
        Instant derniereSoumission
) {
}
