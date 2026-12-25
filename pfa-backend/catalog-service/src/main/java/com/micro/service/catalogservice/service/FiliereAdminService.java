package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.FiliereAdminRequest;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.DemandeInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.FiliereMapper;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Écritures d'administration du catalogue pour les filières.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FiliereAdminService {

    private final FiliereRepository filiereRepository;
    private final EcoleRepository ecoleRepository;
    private final FormationRepository formationRepository;

    @Transactional
    public FiliereDetail creer(FiliereAdminRequest requete, String acteur) {
        EcoleIngenieur ecole = ecoleRepository.findById(requete.ecoleId())
                .orElseThrow(() -> ecoleIntrouvable(requete.ecoleId()));
        Set<DomaineFiliere> domaines = convertirDomaines(requete.domaines());

        Filiere filiere = new Filiere();
        filiere.setNom(requete.nom().trim());
        filiere.setEcole(ecole);
        filiere.setDomaines(domaines);

        Filiere enregistree = filiereRepository.save(filiere);
        log.info("Administration catalogue : creation filiere {} (ecole {}) par {}",
                enregistree.getId(), ecole.getId(), acteur);
        return FiliereMapper.toDetail(enregistree);
    }

    @Transactional
    public FiliereDetail modifier(Long id, FiliereAdminRequest requete, String acteur) {
        Filiere filiere = filiereRepository.findWithEcoleById(id)
                .orElseThrow(() -> filiereIntrouvable(id));
        EcoleIngenieur ecole = ecoleRepository.findById(requete.ecoleId())
                .orElseThrow(() -> ecoleIntrouvable(requete.ecoleId()));
        Set<DomaineFiliere> domaines = convertirDomaines(requete.domaines());

        filiere.setNom(requete.nom().trim());
        filiere.setEcole(ecole);
        if (filiere.getDomaines() == null) {
            filiere.setDomaines(domaines);
        } else {
            filiere.getDomaines().clear();
            filiere.getDomaines().addAll(domaines);
        }

        Filiere enregistree = filiereRepository.save(filiere);
        log.info("Administration catalogue : modification filiere {} par {}", id, acteur);
        return FiliereMapper.toDetail(enregistree);
    }

    @Transactional
    public void supprimer(Long id, String acteur) {
        Filiere filiere = filiereRepository.findWithEcoleById(id)
                .orElseThrow(() -> filiereIntrouvable(id));
        long nombreFormations = formationRepository.countByFiliereId(id);
        if (nombreFormations > 0) {
            throw new ConflitCatalogueException(
                    "FILIERE_NON_VIDE",
                    "Impossible de supprimer la filière " + id + " : elle contient "
                            + nombreFormations + " formation(s)."
            );
        }
        filiereRepository.delete(filiere);
        log.info("Administration catalogue : suppression filiere {} par {}", id, acteur);
    }

    private static Set<DomaineFiliere> convertirDomaines(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            throw new DemandeInvalideException(
                    "DOMAINE_INVALIDE", "Au moins un domaine est obligatoire.");
        }
        Set<DomaineFiliere> domaines = new LinkedHashSet<>();
        for (String code : codes) {
            DomaineFiliere domaine;
            try {
                domaine = DomaineFiliere.depuisCode(code);
            } catch (IllegalArgumentException exception) {
                throw new DemandeInvalideException(
                        "DOMAINE_INVALIDE", "Domaine inconnu : " + code);
            }
            if (domaine == null) {
                throw new DemandeInvalideException(
                        "DOMAINE_INVALIDE", "Domaine inconnu : " + code);
            }
            if (!domaines.add(domaine)) {
                throw new DemandeInvalideException(
                        "DOMAINE_DUPLIQUE",
                        "Le domaine « " + domaine.getCode() + " » est présent plusieurs fois.");
            }
        }
        return domaines;
    }

    private static RessourceIntrouvableException ecoleIntrouvable(Long id) {
        return new RessourceIntrouvableException("École " + id + " introuvable");
    }

    private static RessourceIntrouvableException filiereIntrouvable(Long id) {
        return new RessourceIntrouvableException("Filière " + id + " introuvable");
    }
}
