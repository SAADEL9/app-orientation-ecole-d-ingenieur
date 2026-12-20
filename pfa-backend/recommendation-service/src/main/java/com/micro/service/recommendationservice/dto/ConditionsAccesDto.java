package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;

import java.util.List;

/**
 * Conditions d'accès d'une filière pour la formation retenue : seuil et
 * matières clés du critère d'admission, complétés par les informations de
 * l'école.
 */
public record ConditionsAccesDto(
        Double moyenneMin,
        List<String> matieresCle,
        String typeConcours,
        Integer fraisScolaire
) {

    public ConditionsAccesDto {
        matieresCle = matieresCle == null ? List.of() : List.copyOf(matieresCle);
    }

    public static ConditionsAccesDto depuis(EcoleDto ecole, FormationDto formation) {
        CritereDto critere = formation == null ? null : formation.critere();
        return new ConditionsAccesDto(
                critere == null ? null : critere.moyenneMin(),
                critere == null ? List.of() : critere.matieresCle(),
                ecole == null ? null : ecole.typeConcours(),
                ecole == null ? null : ecole.fraisScolaire()
        );
    }
}
