package com.micro.service.recommendationservice.client.dto;

import java.util.List;

/**
 * Miroir en lecture de {@code CritereAdmissionDto} du catalogue.
 */
public record CritereDto(
        Double moyenneMin,
        List<String> matieresCle
) {
}
