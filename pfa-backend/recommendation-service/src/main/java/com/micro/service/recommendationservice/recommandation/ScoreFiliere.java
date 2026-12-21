package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;

import java.util.List;
import java.util.Objects;

/**
 * Résultat du moteur pour une filière : une seule ligne par filière, sur la
 * formation retenue (celle qui maximise le score).
 *
 * @param rang rang global (1-based) après tri, avant pagination
 * @param filiere filière du référentiel
 * @param formation formation retenue (nulle si la filière n'en propose aucune)
 * @param score score final 0–100
 * @param admissible moyenne au moins égale au seuil de la formation retenue
 * @param sousScoreAcademique sous-score académique de la formation retenue
 * @param criteres les cinq contributions explicables, dans l'ordre des axes
 * @param pointsAttention points d'attention calculés

 */
public record ScoreFiliere(
        int rang,
        FiliereReferenceDto filiere,
        FormationDto formation,
        int score,
        boolean admissible,
        int sousScoreAcademique,
        List<CritereScore> criteres,
        List<PointAttention> pointsAttention
) {
    public ScoreFiliere {
        Objects.requireNonNull(filiere, "filiere");
        criteres = List.copyOf(Objects.requireNonNull(criteres, "criteres"));
        pointsAttention = List.copyOf(Objects.requireNonNull(pointsAttention, "pointsAttention"));
    }

    public ScoreFiliere avecRang(int nouveauRang) {
        return new ScoreFiliere(nouveauRang, filiere, formation, score, admissible,
                sousScoreAcademique, criteres, pointsAttention);
    }

    public Long filiereId() {
        return filiere.id();
    }

    public String filiereNom() {
        return filiere.nom();
    }
}
