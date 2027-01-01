package com.micro.service.catalogservice.mapper;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Mapping manuel {@link Filiere} vers les DTO exposés par l'API.
 */
public final class FiliereMapper {

    private FiliereMapper() {
    }

    public static FiliereResume toResume(Filiere filiere) {
        return new FiliereResume(
                filiere.getId(),
                filiere.getNom(),
                EcoleMapper.toResume(filiere.getEcole()),
                toDomaines(filiere.getDomaines())
        );
    }

    public static FiliereDetail toDetail(Filiere filiere) {
        return new FiliereDetail(
                filiere.getId(),
                filiere.getNom(),
                EcoleMapper.toResume(filiere.getEcole()),
                toDomaines(filiere.getDomaines()),
                toFormations(filiere)
        );
    }

    public static FiliereAvecFormations toAvecFormations(Filiere filiere) {
        return new FiliereAvecFormations(
                filiere.getId(),
                filiere.getNom(),
                toDomaines(filiere.getDomaines()),
                toFormations(filiere)
        );
    }

    public static FormationDto toFormation(Formation formation) {
        return new FormationDto(
                formation.getId(),
                formation.getNom(),
                formation.getNiveau(),
                formation.getDuree(),
                formation.getDescription(),
                toCritere(formation.getCritere()),
                formation.getAlternance()
        );
    }

    public static CritereAdmissionDto toCritere(CritereAdmission critere) {
        if (critere == null) {
            return null;
        }
        List<String> matieresCle = critere.getMatieresCle() == null
                ? List.of()
                : List.copyOf(critere.getMatieresCle());

        return new CritereAdmissionDto(critere.getMoyenneMin(), matieresCle);
    }

    /**
     * Expose les domaines dans l'ordre de déclaration de l'énumération pour un
     * rendu stable, quel que soit l'ordre de chargement depuis la base.
     */
    public static List<DomaineFiliere> toDomaines(Set<DomaineFiliere> domaines) {
        if (domaines == null || domaines.isEmpty()) {
            return List.of();
        }
        return domaines.stream()
                .sorted(Comparator.comparingInt(DomaineFiliere::ordinal))
                .toList();
    }

    private static List<FormationDto> toFormations(Filiere filiere) {
        if (filiere.getFormations() == null) {
            return List.of();
        }
        return filiere.getFormations().stream()
                .map(FiliereMapper::toFormation)
                .toList();
    }
}
