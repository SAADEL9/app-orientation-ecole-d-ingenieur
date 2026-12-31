package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.FiliereMapper;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.specification.FiliereSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FiliereService {

    public static final Set<String> CHAMPS_TRIABLES = Set.of("nom");

    private final FiliereRepository filiereRepository;

    public Page<FiliereResume> lister(CatalogueFilter filtre, Pageable pageable) {
        return filiereRepository.findAll(construireSpecification(filtre), pageable)
                .map(FiliereMapper::toResume);
    }

    /**
     * Référentiel complet des filières, trié par identifiant, destiné au moteur
     * de recommandation : toutes les données nécessaires en un seul appel.
     */
    public List<FiliereDetail> listerReference() {
        return filiereRepository.findAllByOrderByIdAsc().stream()
                .map(FiliereMapper::toDetail)
                .toList();
    }

    public FiliereDetail obtenir(Long id) {
        Filiere filiere = filiereRepository.findWithEcoleById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Filière " + id + " introuvable"));
        return FiliereMapper.toDetail(filiere);
    }

    private Specification<Filiere> construireSpecification(CatalogueFilter filtre) {
        Specification<Filiere> specification = Specification.unrestricted();
        if (filtre.statut() != null) {
            specification = specification.and(FiliereSpecifications.avecStatut(filtre.statut()));
        }
        if (filtre.ville() != null) {
            specification = specification.and(FiliereSpecifications.avecVille(filtre.ville()));
        }
        if (filtre.nom() != null) {
            specification = specification.and(FiliereSpecifications.avecNom(filtre.nom()));
        }
        if (filtre.filiere() != null) {
            specification = specification.and(FiliereSpecifications.avecFiliere(filtre.filiere()));
        }
        if (filtre.fraisMax() != null) {
            specification = specification.and(FiliereSpecifications.avecFraisMax(filtre.fraisMax()));
        }
        if (filtre.niveau() != null) {
            specification = specification.and(FiliereSpecifications.avecNiveau(filtre.niveau()));
        }
        return specification;
    }
}
