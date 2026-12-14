package com.micro.service.profileservice.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ReleveNotesDto(
        UUID id,
        String anneeScolaire,
        String filiereCode,
        BigDecimal moyenne,
        List<NoteMatiereDto> notes
) {
    public ReleveNotesDto(UUID id, String anneeScolaire, BigDecimal moyenne, List<NoteMatiereDto> notes) {
        this(id, anneeScolaire, null, moyenne, notes);
    }
}
