package com.micro.service.recommendationservice.client.dto;

import com.micro.service.recommendationservice.dto.DomaineCode;

import java.util.List;

/**
 * Miroir en lecture de {@code FiliereDetail} exposé par
 * {@code GET /catalog/filieres/reference}. Les domaines réutilisent les codes
 * canoniques partagés avec le questionnaire.
 */
public record FiliereReferenceDto(
        Long id,
        String nom,
        EcoleDto ecole,
        List<DomaineCode> domaines,
        List<FormationDto> formations
) {
}
