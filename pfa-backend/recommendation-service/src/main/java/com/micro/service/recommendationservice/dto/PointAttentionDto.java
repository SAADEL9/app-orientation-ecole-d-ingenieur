package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.recommandation.PointAttention;

import java.util.Objects;

/**
 * Point d'attention exposé par l'API de classement (US16) : code stable,
 * gravité et message français construit avec les valeurs réelles.
 */
public record PointAttentionDto(
        String code,
        PointAttention.Gravite gravite,
        String message
) {

    public PointAttentionDto {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(gravite, "gravite");
        Objects.requireNonNull(message, "message");
    }

    public static PointAttentionDto depuis(PointAttention point) {
        Objects.requireNonNull(point, "point");
        return new PointAttentionDto(point.code(), point.gravite(), point.message());
    }
}
