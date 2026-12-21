package com.micro.service.recommendationservice.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Réponse de {@code GET /recommendation/questionnaire/derniere}.
 * Une soumission enregistrée avant le versionnage (version nulle en base) est
 * exposée en version 1.
 */
public record DerniereSoumissionResponse(UUID id, Instant submittedAt, int version) {
}
