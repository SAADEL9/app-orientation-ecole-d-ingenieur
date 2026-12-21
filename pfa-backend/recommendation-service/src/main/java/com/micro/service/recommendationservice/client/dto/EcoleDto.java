package com.micro.service.recommendationservice.client.dto;

/**
 * Miroir en lecture de {@code EcoleResume} du catalogue.
 */
public record EcoleDto(
        Long id,
        String nom,
        StatutEcoleCode statut,
        String ville,
        String typeConcours,
        Integer fraisScolaire
) {
}
