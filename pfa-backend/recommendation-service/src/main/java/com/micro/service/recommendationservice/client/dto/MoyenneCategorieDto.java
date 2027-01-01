package com.micro.service.recommendationservice.client.dto;

import java.math.BigDecimal;

/**
 * Miroir en lecture de {@code MoyenneCategorieDto} du service profil.
 */
public record MoyenneCategorieDto(
        CategorieMatiereCode categorie,
        BigDecimal moyenne
) {
}
