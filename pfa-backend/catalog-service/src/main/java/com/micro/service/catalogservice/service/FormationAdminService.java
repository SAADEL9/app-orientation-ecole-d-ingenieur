package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.CritereAdmissionRequest;
import com.micro.service.catalogservice.dto.FormationAdminRequest;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.exception.DemandeInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.FiliereMapper;
import com.micro.service.catalogservice.repository.CritereAdmissionRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Écritures d'administration du catalogue pour les formations et leurs
 * critères d'admission.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FormationAdminService {

    private final FormationRepository formationRepository;
    private final FiliereRepository filiereRepository;
    private final CritereAdmissionRepository critereRepository;

    @Transactional
    public FormationDto creer(Long filiereId, FormationAdminRequest requete, String acteur) {
        Filiere filiere = filiereRepository.findById(filiereId)
                .orElseThrow(() -> filiereIntrouvable(filiereId));
        Formation formation = new Formation();
        appliquer(formation, requete);
        formation.setFiliere(filiere);
        Formation enregistree = formationRepository.save(formation);
        log.info("Administration catalogue : creation formation {} (filiere {}) par {}",
                enregistree.getId(), filiereId, acteur);
        return FiliereMapper.toFormation(enregistree);
    }

    @Transactional
    public FormationDto modifier(Long id, FormationAdminRequest requete, String acteur) {
        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> formationIntrouvable(id));
        appliquer(formation, requete);
        Formation enregistree = formationRepository.save(formation);
        log.info("Administration catalogue : modification formation {} par {}", id, acteur);
        return FiliereMapper.toFormation(enregistree);
    }

    @Transactional
    public void supprimer(Long id, String acteur) {
        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> formationIntrouvable(id));
        formationRepository.delete(formation);
        log.info("Administration catalogue : suppression formation {} par {}", id, acteur);
    }

    @Transactional
    public CritereAdmissionDto enregistrerCritere(Long formationId,
                                                  CritereAdmissionRequest requete,
                                                  String acteur) {
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> formationIntrouvable(formationId));
        List<String> matieres = normaliserMatieres(requete.matieresCle());

        CritereAdmission critere = formation.getCritere();
        boolean creation = critere == null;
        if (creation) {
            critere = new CritereAdmission();
            critere.setFormation(formation);
        }
        critere.setMoyenneMin(requete.moyenneMin());
        if (critere.getMatieresCle() == null) {
            critere.setMatieresCle(new ArrayList<>(matieres));
        } else {
            critere.getMatieresCle().clear();
            critere.getMatieresCle().addAll(matieres);
        }
        if (creation) {
            formation.setCritere(critere);
        }

        CritereAdmission enregistre = critereRepository.save(critere);
        log.info("Administration catalogue : {} critere d'admission de la formation {} par {}",
                creation ? "creation" : "mise a jour", formationId, acteur);
        return FiliereMapper.toCritere(enregistre);
    }

    @Transactional
    public void supprimerCritere(Long formationId, String acteur) {
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> formationIntrouvable(formationId));
        CritereAdmission critere = formation.getCritere();
        if (critere == null) {
            throw new RessourceIntrouvableException(
                    "CRITERE_INTROUVABLE",
                    "Aucun critère d'admission pour la formation " + formationId);
        }
        formation.setCritere(null);
        critereRepository.delete(critere);
        log.info("Administration catalogue : suppression critere d'admission de la formation {} par {}",
                formationId, acteur);
    }

    private static void appliquer(Formation formation, FormationAdminRequest requete) {
        formation.setNom(requete.nom().trim());
        formation.setNiveau(nettoyer(requete.niveau()));
        formation.setDuree(requete.duree());
        formation.setDescription(nettoyer(requete.description()));
        formation.setAlternance(requete.alternance());
    }

    private static List<String> normaliserMatieres(List<String> matieres) {
        if (matieres == null) {
            return List.of();
        }
        List<String> resultat = new ArrayList<>();
        Set<String> vues = new HashSet<>();
        for (String matiere : matieres) {
            if (matiere == null) {
                throw new DemandeInvalideException(
                        "MATIERE_INVALIDE", "Une matière clé ne peut pas être vide.");
            }
            String propre = matiere.trim();
            if (propre.isEmpty()) {
                throw new DemandeInvalideException(
                        "MATIERE_INVALIDE", "Une matière clé ne peut pas être vide.");
            }
            if (propre.length() > 60) {
                throw new DemandeInvalideException(
                        "MATIERE_INVALIDE", "Une matière clé ne doit pas dépasser 60 caractères.");
            }
            String cle = propre.toLowerCase(Locale.ROOT);
            if (!vues.add(cle)) {
                throw new DemandeInvalideException(
                        "MATIERE_DUPLIQUEE",
                        "La matière clé « " + propre + " » est présente plusieurs fois.");
            }
            resultat.add(propre);
        }
        return resultat;
    }

    private static String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String nettoyee = valeur.trim();
        return nettoyee.isEmpty() ? null : nettoyee;
    }

    private static RessourceIntrouvableException filiereIntrouvable(Long id) {
        return new RessourceIntrouvableException("Filière " + id + " introuvable");
    }

    private static RessourceIntrouvableException formationIntrouvable(Long id) {
        return new RessourceIntrouvableException("Formation " + id + " introuvable");
    }
}
