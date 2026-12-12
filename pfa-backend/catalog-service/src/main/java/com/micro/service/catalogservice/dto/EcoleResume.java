package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.StatutEcole;

public record EcoleResume(
        Long id,
        String nom,
        StatutEcole statut,
        String ville,
        String typeConcours,
        Integer fraisScolaire
) {
}
