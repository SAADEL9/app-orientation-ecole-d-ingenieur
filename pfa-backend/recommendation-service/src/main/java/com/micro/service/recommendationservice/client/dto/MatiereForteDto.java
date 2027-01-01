package com.micro.service.recommendationservice.client.dto;

import java.math.BigDecimal;

/**
 * Miroir en lecture de {@code MatiereForteDto} du service profil. {@code note}
 * est ramenée sur 20 par le service profil.
 */
public record MatiereForteDto(
        String matiereCode,
        String matiere,
        CategorieMatiereCode categorie,
        BigDecimal note
) {
}
