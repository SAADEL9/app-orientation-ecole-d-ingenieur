package com.micro.service.profileservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StudentProfileDto(
        String niveauEtudes,
        String typeBacOuDiplome,
        Integer anneeBac,
        String mentionBac,
        BigDecimal moyenneBac,
        BigDecimal moyenneExamenRegional,
        BigDecimal moyenneExamenNational,
        BigDecimal moyenne,
        String ville,
        boolean complet,
        Instant modifieLe
) {
    public static StudentProfileDto vide() {
        return new StudentProfileDto("Bac", null, null, null, null, null, null, null, null, false, null);
    }
}
