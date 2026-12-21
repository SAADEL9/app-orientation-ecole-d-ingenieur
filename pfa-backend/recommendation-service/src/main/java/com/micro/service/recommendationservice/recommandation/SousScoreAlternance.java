package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.dto.AlternanceCode;

import java.util.List;
import java.util.Objects;

/**
 * Sous-score d'alternance (0–100).
 *
 * <ul>
 *   <li>{@code oui} : 100 si au moins une formation de la filière est en
 *       alternance, sinon 30 ;</li>
 *   <li>{@code non} : 100 si aucune formation n'est en alternance, sinon 70 ;</li>
 *   <li>{@code peu_importe} : 80 ;</li>
 *   <li>souhait absent ({@code null}) : 60.</li>
 * </ul>
 */
public final class SousScoreAlternance {

    private SousScoreAlternance() {
    }

    public record Resultat(int score, String explication) {
    }

    public static Resultat calculer(AlternanceCode souhait, List<FormationDto> formations) {
        boolean proposee = formations != null && formations.stream()
                .filter(Objects::nonNull)
                .anyMatch(formation -> Boolean.TRUE.equals(formation.alternance()));
        if (souhait == null) {
            return new Resultat(60, GenerateurExplication.alternanceNeutre());
        }
        return switch (souhait) {
            case OUI -> proposee
                    ? new Resultat(100, GenerateurExplication.alternanceOuiDisponible())
                    : new Resultat(30, GenerateurExplication.alternanceOuiIndisponible());
            case NON -> proposee
                    ? new Resultat(70, GenerateurExplication.alternanceNonMaisDisponible())
                    : new Resultat(100, GenerateurExplication.alternanceNonRespectee());
            case PEU_IMPORTE -> new Resultat(80, GenerateurExplication.alternancePeuImporte());
        };
    }
}
