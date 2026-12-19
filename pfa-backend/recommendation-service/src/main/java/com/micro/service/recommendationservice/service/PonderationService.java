package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.entity.PonderationUtilisateur;
import com.micro.service.recommendationservice.exception.PonderationInvalideException;
import com.micro.service.recommendationservice.recommandation.Ponderation;
import com.micro.service.recommendationservice.repository.PonderationUtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lecture et enregistrement des pondérations personnelles d'un compte (US17).
 *
 * <p>Sans ligne enregistrée, la lecture renvoie les pondérations par défaut
 * avec {@code personnalisee=false}. L'enregistrement est idempotent : une
 * seule ligne par compte, mise à jour avec un nouvel horodatage.</p>
 */
@Service
@RequiredArgsConstructor
public class PonderationService {

    private final PonderationUtilisateurRepository repository;

    @Transactional(readOnly = true)
    public PonderationDto lire(UUID userId) {
        return repository.findById(userId)
                .map(this::versDto)
                .orElseGet(() -> PonderationDto.depuis(Ponderation.DEFAUTS, false));
    }

    @Transactional
    public PonderationDto enregistrer(UUID userId, PonderationRequest requete) {
        verifier(requete);
        PonderationUtilisateur entite = repository.findById(userId)
                .orElseGet(() -> {
                    PonderationUtilisateur nouvelle = new PonderationUtilisateur();
                    nouvelle.setUserId(userId);
                    return nouvelle;
                });
        entite.setAcademique(requete.academique());
        entite.setDomaine(requete.domaine());
        entite.setContraintes(requete.contraintes());
        entite.setObjectifs(requete.objectifs());
        entite.setAlternance(requete.alternance());
        entite.setUpdatedAt(Instant.now());
        return versDto(repository.save(entite));
    }

    private PonderationDto versDto(PonderationUtilisateur entite) {
        Ponderation ponderation = new Ponderation(
                entite.getAcademique(),
                entite.getDomaine(),
                entite.getContraintes(),
                entite.getObjectifs(),
                entite.getAlternance()
        );
        return PonderationDto.depuis(ponderation, true);
    }

    private void verifier(PonderationRequest requete) {
        if (requete == null) {
            throw new PonderationInvalideException("Les pondérations sont obligatoires");
        }
        Map<String, String> champs = new LinkedHashMap<>();
        verifierPoids(champs, "academique", "académique", requete.academique());
        verifierPoids(champs, "domaine", "domaine", requete.domaine());
        verifierPoids(champs, "contraintes", "contraintes", requete.contraintes());
        verifierPoids(champs, "objectifs", "objectifs", requete.objectifs());
        verifierPoids(champs, "alternance", "alternance", requete.alternance());
        if (!champs.isEmpty()) {
            throw new PonderationInvalideException("Un ou plusieurs poids sont invalides", champs);
        }
    }

    private void verifierPoids(Map<String, String> champs, String cle, String libelle, Integer valeur) {
        if (valeur == null) {
            champs.put(cle, "Le poids " + libelle + " est obligatoire");
        } else if (valeur < 0 || valeur > 100) {
            champs.put(cle, "Le poids " + libelle + " doit être compris entre 0 et 100");
        }
    }
}
