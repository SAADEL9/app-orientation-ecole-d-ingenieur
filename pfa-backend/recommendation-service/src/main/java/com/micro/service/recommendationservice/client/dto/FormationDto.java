package com.micro.service.recommendationservice.client.dto;

/**
 * Miroir en lecture de {@code FormationDto} du catalogue.
 */
public record FormationDto(
        Long id,
        String nom,
        String niveau,
        Integer duree,
        String description,
        CritereDto critere,
        Boolean alternance
) {
}
