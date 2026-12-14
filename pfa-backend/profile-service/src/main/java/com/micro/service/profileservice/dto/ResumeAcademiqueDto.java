package com.micro.service.profileservice.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Résumé académique destiné à l'affichage et, plus tard, au moteur de
 * recommandation (moyennes par catégorie, matières fortes, progression).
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
