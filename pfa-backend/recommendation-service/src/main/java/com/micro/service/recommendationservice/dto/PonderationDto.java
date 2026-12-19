package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.recommandation.Ponderation;

/**
 * Réponse de {@code GET}/{@code PUT /recommendation/ponderation}.
 *
 * <p>Les cinq poids sont les valeurs stockées telles quelles ; {@code poidsEffectifs}
 * sont les poids normalisés pour que leur somme fasse 100 (ou les défauts si la
 * somme stockée est nulle). {@code personnalisee} vaut {@code true} dès qu'une
 * ligne existe pour le compte.</p>
 */
public record PonderationDto(
        int academique,
        int domaine,
        int contraintes,
        int objectifs,
        int alternance,
        Ponderation.PoidsEffectifs poidsEffectifs,
        boolean personnalisee
) {

    public static PonderationDto depuis(Ponderation ponderation, boolean personnalisee) {
        return new PonderationDto(
                ponderation.academique(),
                ponderation.domaine(),
                ponderation.contraintes(),
                ponderation.objectifs(),
                ponderation.alternance(),
                ponderation.poidsEffectifs(),
                personnalisee
        );
    }
}
