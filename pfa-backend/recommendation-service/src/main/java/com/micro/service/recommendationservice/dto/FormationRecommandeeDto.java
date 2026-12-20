package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.client.dto.FormationDto;

/**
 * Formation retenue pour une filière (celle qui maximise le score) telle
 * qu'exposée dans le classement.
 */
public record FormationRecommandeeDto(
        Long id,
        String nom,
        String niveau,
        Integer duree,
        Boolean alternance
) {

    public static FormationRecommandeeDto depuis(FormationDto formation) {
        if (formation == null) {
            return null;
        }
        return new FormationRecommandeeDto(
                formation.id(),
                formation.nom(),
                formation.niveau(),
                formation.duree(),
                formation.alternance()
        );
    }
}
