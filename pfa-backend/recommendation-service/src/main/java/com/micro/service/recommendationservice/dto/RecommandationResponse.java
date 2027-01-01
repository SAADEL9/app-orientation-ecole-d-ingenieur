package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.recommandation.MoteurRecommandation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Réponse du classement personnalisé ({@code GET /recommendation/recommandations}
 * et {@code POST /recommendation/recommandations/apercu}).
 *
 * <p>{@code page} et {@code size} décrivent la fenêtre demandée, {@code total}
 * le nombre de filières classées avant pagination et {@code items} la tranche
 * demandée avec ses rangs globaux.</p>
 */
public record RecommandationResponse(
        Instant calculeLe,
        boolean profilUtilise,
        PonderationDto ponderation,
        int page,
        int size,
        int total,
        List<RecommandationFiliereDto> items,
        List<MoteurRecommandation.CritereNonEvaluable> criteresNonEvaluables
) {

    public RecommandationResponse {
        Objects.requireNonNull(calculeLe, "calculeLe");
        Objects.requireNonNull(ponderation, "ponderation");
        items = items == null ? List.of() : List.copyOf(items);
        criteresNonEvaluables = criteresNonEvaluables == null
                ? List.of()
                : List.copyOf(criteresNonEvaluables);
    }
}
