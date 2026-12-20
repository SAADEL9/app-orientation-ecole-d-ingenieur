package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.recommandation.CritereScore;
import com.micro.service.recommendationservice.recommandation.PointAttention;
import com.micro.service.recommendationservice.recommandation.ScoreFiliere;

import java.util.List;
import java.util.Objects;

/**
 * Ligne de classement d'une filière : rang global, identité, école, domaines,
 * formation retenue, score, admissibilité, conditions d'accès, contributions
 * explicables et points d'attention.
 */
public record RecommandationFiliereDto(
        int rang,
        Long filiereId,
        String filiereNom,
        EcoleDto ecole,
        List<DomaineCode> domaines,
        FormationRecommandeeDto formation,
        int score,
        boolean admissible,
        ConditionsAccesDto conditionsAcces,
        List<CritereScore> criteres,
        List<PointAttention> pointsAttention
) {

    public RecommandationFiliereDto {
        domaines = domaines == null
                ? List.of()
                : domaines.stream().filter(Objects::nonNull).toList();
        criteres = criteres == null ? List.of() : List.copyOf(criteres);
        pointsAttention = pointsAttention == null ? List.of() : List.copyOf(pointsAttention);
    }

    public static RecommandationFiliereDto depuis(ScoreFiliere score) {
        Objects.requireNonNull(score, "score");
        FiliereReferenceDto filiere = score.filiere();
        EcoleDto ecole = filiere.ecole();
        return new RecommandationFiliereDto(
                score.rang(),
                filiere.id(),
                filiere.nom(),
                ecole,
                filiere.domaines(),
                FormationRecommandeeDto.depuis(score.formation()),
                score.score(),
                score.admissible(),
                ConditionsAccesDto.depuis(ecole, score.formation()),
                score.criteres(),
                score.pointsAttention()
        );
    }
}
