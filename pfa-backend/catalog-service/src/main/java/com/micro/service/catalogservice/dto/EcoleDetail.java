package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.StatutEcole;

import java.util.List;

public record EcoleDetail(
        Long id,
        String nom,
        StatutEcole statut,
        String ville,
        String typeConcours,
        Integer fraisScolaire,
        List<FiliereAvecFormations> filieres
) {
}
