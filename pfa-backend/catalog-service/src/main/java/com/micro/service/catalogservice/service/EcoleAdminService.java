package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.EcoleAdminRequest;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.EcoleMapper;
import com.micro.service.catalogservice.repository.EcoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Écritures d'administration du catalogue pour les écoles.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class EcoleAdminService {

    private final EcoleRepository ecoleRepository;

    @Transactional
    public EcoleDetail creer(EcoleAdminRequest requete, String acteur) {
        EcoleIngenieur ecole = new EcoleIngenieur();
        appliquer(ecole, requete);
        EcoleIngenieur enregistree = ecoleRepository.save(ecole);
        log.info("Administration catalogue : creation ecole {} par {}", enregistree.getId(), acteur);
        return EcoleMapper.toDetail(enregistree);
    }

    @Transactional
    public EcoleDetail modifier(Long id, EcoleAdminRequest requete, String acteur) {
        EcoleIngenieur ecole = ecoleRepository.findWithFilieresById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("École " + id + " introuvable"));
        appliquer(ecole, requete);
        EcoleIngenieur enregistree = ecoleRepository.save(ecole);
        log.info("Administration catalogue : modification ecole {} par {}", id, acteur);
        return EcoleMapper.toDetail(enregistree);
    }

    @Transactional
    public void supprimer(Long id, String acteur) {
        EcoleIngenieur ecole = ecoleRepository.findWithFilieresById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("École " + id + " introuvable"));
        if (ecole.getFilieres() != null && !ecole.getFilieres().isEmpty()) {
            throw new ConflitCatalogueException(
                    "ECOLE_NON_VIDE",
                    "Impossible de supprimer l'école " + id + " : elle contient "
                            + ecole.getFilieres().size() + " filière(s)."
            );
        }
        ecoleRepository.delete(ecole);
        log.info("Administration catalogue : suppression ecole {} par {}", id, acteur);
    }

    private static void appliquer(EcoleIngenieur ecole, EcoleAdminRequest requete) {
        ecole.setNom(requete.nom().trim());
        ecole.setStatut(requete.statut());
        ecole.setVille(requete.ville().trim());
        ecole.setTypeConcours(nettoyer(requete.typeConcours()));
        ecole.setFraisScolaire(requete.fraisScolaire());
    }

    private static String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String nettoyee = valeur.trim();
        return nettoyee.isEmpty() ? null : nettoyee;
    }
}
