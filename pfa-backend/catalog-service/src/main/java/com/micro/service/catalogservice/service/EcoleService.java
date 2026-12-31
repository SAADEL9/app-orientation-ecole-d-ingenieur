package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.EcoleMapper;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.specification.EcoleSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EcoleService {

    public static final Set<String> CHAMPS_TRIABLES = Set.of("nom", "ville", "fraisScolaire");

    private final EcoleRepository ecoleRepository;

    public Page<EcoleResume> lister(CatalogueFilter filtre, Pageable pageable) {
        return ecoleRepository.findAll(construireSpecification(filtre), pageable)
                .map(EcoleMapper::toResume);
    }

    public EcoleDetail obtenir(Long id) {
        EcoleIngenieur ecole = ecoleRepository.findWithFilieresById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("École " + id + " introuvable"));
        return EcoleMapper.toDetail(ecole);
    }

    private Specification<EcoleIngenieur> construireSpecification(CatalogueFilter filtre) {
        Specification<EcoleIngenieur> specification = Specification.unrestricted();
        if (filtre.statut() != null) {
            specification = specification.and(EcoleSpecifications.avecStatut(filtre.statut()));
        }
        if (filtre.ville() != null) {
            specification = specification.and(EcoleSpecifications.avecVille(filtre.ville()));
        }
        if (filtre.nom() != null) {
            specification = specification.and(EcoleSpecifications.avecNom(filtre.nom()));
        }
        if (filtre.filiere() != null) {
            specification = specification.and(EcoleSpecifications.avecFiliere(filtre.filiere()));
        }
        if (filtre.fraisMax() != null) {
            specification = specification.and(EcoleSpecifications.avecFraisMax(filtre.fraisMax()));
        }
        if (filtre.niveau() != null) {
            specification = specification.and(EcoleSpecifications.avecNiveau(filtre.niveau()));
        }
        return specification;
    }
}
