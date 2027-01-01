package com.micro.service.recommendationservice.client.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Miroir en lecture de {@code ResumeAcademiqueDto} exposé par
 * {@code GET /profile/releves/resume}.
 */
public record ResumeAcademiqueDto(
        BigDecimal moyenneGenerale,
        BigDecimal moyennePremiereBac,
        BigDecimal moyenneDeuxiemeBac,
        BigDecimal progression,
        List<MoyenneCategorieDto> moyennesParCategorie,
        List<MatiereForteDto> meilleuresMatieres
) {
}
