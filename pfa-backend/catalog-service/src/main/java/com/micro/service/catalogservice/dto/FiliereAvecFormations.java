package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.DomaineFiliere;

import java.util.List;

public record FiliereAvecFormations(
        Long id,
        String nom,
        List<DomaineFiliere> domaines,
        List<FormationDto> formations
) {
}
