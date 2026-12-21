package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;

import java.util.List;

/**
 * Conditions d'accès d'une filière pour la formation retenue : seuil et
 * matières clés du critère d'admission, puis informations de l'école et de la
 * formation retenue (US16).
 */
public record ConditionsAccesDto(
        Double moyenneMin,
        List<String> matieresCle,
        String typeConcours,
        Integer fraisScolaire,
        StatutEcoleCode statut,
        String ville,
        String niveau,
        Integer duree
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
                ecole == null ? null : ecole.fraisScolaire(),
                ecole == null ? null : ecole.statut(),
                ecole == null ? null : ecole.ville(),
                formation == null ? null : formation.niveau(),
                formation == null ? null : formation.duree()
        );
    }
}
