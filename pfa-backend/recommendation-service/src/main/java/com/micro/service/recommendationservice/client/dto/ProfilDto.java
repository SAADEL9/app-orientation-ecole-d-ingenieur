package com.micro.service.recommendationservice.client.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Miroir en lecture de {@code StudentProfileDto} du service profil.
 */
public record ProfilDto(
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
}
