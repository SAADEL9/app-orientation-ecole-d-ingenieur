package com.micro.service.catalogservice.dto;

import java.util.List;

public record FiliereDetail(
        Long id,
        String nom,
        EcoleResume ecole,
        List<FormationDto> formations
) {
}
