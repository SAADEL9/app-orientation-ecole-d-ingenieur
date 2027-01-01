package com.micro.service.recommendationservice.recommandation;

import java.util.Objects;

/**
 * Point d'attention calculé sur une filière (US16).
 *
 * @param code code stable du point d'attention (tableau §4 du plan)
 * @param gravite niveau de gravité, du plus fort au plus faible
 * @param message message en français construit avec les valeurs réelles
 */
public record PointAttention(String code, Gravite gravite, String message) {

    public PointAttention {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(gravite, "gravite");
        Objects.requireNonNull(message, "message");
    }

    /** Gravité d'un point d'attention, ordonnée du plus fort au plus faible. */
    public enum Gravite {
        BLOQUANT,
        ATTENTION,
        INFO
    }
}
