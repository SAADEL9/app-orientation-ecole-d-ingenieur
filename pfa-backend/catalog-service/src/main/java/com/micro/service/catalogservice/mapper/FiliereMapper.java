package com.micro.service.catalogservice.mapper;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;

import java.util.List;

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
                EcoleMapper.toResume(filiere.getEcole())
        );
    }

    public static FiliereDetail toDetail(Filiere filiere) {
        return new FiliereDetail(
                filiere.getId(),
                filiere.getNom(),
                EcoleMapper.toResume(filiere.getEcole()),
                toFormations(filiere)
        );
    }

    public static FiliereAvecFormations toAvecFormations(Filiere filiere) {
        return new FiliereAvecFormations(
                filiere.getId(),
                filiere.getNom(),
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
                toCritere(formation.getCritere())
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

    private static List<FormationDto> toFormations(Filiere filiere) {
        if (filiere.getFormations() == null) {
            return List.of();
        }
        return filiere.getFormations().stream()
                .map(FiliereMapper::toFormation)
                .toList();
    }
}
