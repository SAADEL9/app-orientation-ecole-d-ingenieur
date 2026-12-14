package com.micro.service.profileservice.dto;

import com.micro.service.profileservice.catalogue.NiveauBac;

import java.util.List;

public record FiliereBacDto(
        String code,
        String nom,
        NiveauBac niveau,
        List<MatiereBacDto> matieres
) {
}
