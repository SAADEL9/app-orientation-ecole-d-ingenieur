package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.StatistiquesCatalogueDto;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/** Agrégats du catalogue calculés en base (comptages et group by), sans charger les entités. */
@Service
@RequiredArgsConstructor
public class StatistiquesCatalogueService {

    private final EcoleRepository ecoles;
    private final FiliereRepository filieres;
    private final FormationRepository formations;

    @Transactional(readOnly = true)
    public StatistiquesCatalogueDto statistiques() {
        List<StatistiquesCatalogueDto.RepartitionVille> repartitionVilles = ecoles.compterParVille().stream()
                .map(ville -> new StatistiquesCatalogueDto.RepartitionVille(ville.getVille(), ville.getEcoles()))
                .sorted(Comparator.comparingLong(StatistiquesCatalogueDto.RepartitionVille::ecoles)
                        .reversed()
                        .thenComparing(StatistiquesCatalogueDto.RepartitionVille::ville))
                .toList();
        List<StatistiquesCatalogueDto.RepartitionDomaine> repartitionDomaines = filieres.compterParDomaine().stream()
                .map(domaine -> new StatistiquesCatalogueDto.RepartitionDomaine(
                        domaine.getDomaine().getCode(), domaine.getFilieres()))
                .sorted(Comparator.comparingLong(StatistiquesCatalogueDto.RepartitionDomaine::filieres)
                        .reversed()
                        .thenComparing(StatistiquesCatalogueDto.RepartitionDomaine::domaine))
                .toList();
        return new StatistiquesCatalogueDto(
                ecoles.count(),
                ecoles.countByStatut(StatutEcole.PUBLIC),
                ecoles.countByStatut(StatutEcole.PRIVE),
                filieres.count(),
                formations.count(),
                formations.countByCritereIsNotNull(),
                repartitionVilles,
                repartitionDomaines
        );
    }
}
