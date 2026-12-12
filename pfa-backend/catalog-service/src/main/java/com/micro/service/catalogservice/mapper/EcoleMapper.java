package com.micro.service.catalogservice.mapper;

import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.entity.EcoleIngenieur;

import java.util.List;

/**
 * Mapping manuel {@link EcoleIngenieur} vers les DTO exposés par l'API.
 */
public final class EcoleMapper {

    private EcoleMapper() {
    }

    public static EcoleResume toResume(EcoleIngenieur ecole) {
        return new EcoleResume(
                ecole.getId(),
                ecole.getNom(),
                ecole.getStatut(),
                ecole.getVille(),
                ecole.getTypeConcours(),
                ecole.getFraisScolaire()
        );
    }

    public static EcoleDetail toDetail(EcoleIngenieur ecole) {
        List<FiliereAvecFormations> filieres = ecole.getFilieres() == null
                ? List.of()
                : ecole.getFilieres().stream()
                        .map(FiliereMapper::toAvecFormations)
                        .toList();

        return new EcoleDetail(
                ecole.getId(),
                ecole.getNom(),
                ecole.getStatut(),
                ecole.getVille(),
                ecole.getTypeConcours(),
                ecole.getFraisScolaire(),
                filieres
        );
    }
}
