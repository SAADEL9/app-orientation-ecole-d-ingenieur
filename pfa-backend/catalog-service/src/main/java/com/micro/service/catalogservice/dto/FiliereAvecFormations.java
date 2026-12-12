package com.micro.service.catalogservice.dto;

import java.util.List;

public record FiliereAvecFormations(
        Long id,
        String nom,
        List<FormationDto> formations
) {
}
