package com.micro.service.catalogservice.dto;

import java.util.List;

/** Compteurs agrégés du catalogue pour le tableau de bord administrateur (US34). */
public record StatistiquesCatalogueDto(
        long totalEcoles,
        long ecolesPubliques,
        long ecolesPrivees,
        long totalFilieres,
        long totalFormations,
        long formationsAvecCritere,
        List<RepartitionVille> repartitionVilles,
        List<RepartitionDomaine> repartitionDomaines
) {

    public record RepartitionVille(String ville, long ecoles) {
    }

    public record RepartitionDomaine(String domaine, long filieres) {
    }
}
