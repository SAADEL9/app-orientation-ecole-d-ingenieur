package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.client.CatalogueClient;
import com.micro.service.recommendationservice.client.ProfilClient;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.dto.RecommandationFiliereDto;
import com.micro.service.recommendationservice.dto.RecommandationResponse;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.exception.PaginationInvalideException;
import com.micro.service.recommendationservice.recommandation.MoteurRecommandation;
import com.micro.service.recommendationservice.recommandation.Ponderation;
import com.micro.service.recommendationservice.recommandation.ScoreFiliere;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Orchestration du classement personnalisé (US14–US16) : dernière soumission
 * du questionnaire → profil et relevé (dégradation gracieuse) → référentiel du
 * catalogue (un seul appel) → moteur de score → pagination.
 *
 * <p>Le tri et les rangs globaux sont calculés par le moteur avant toute
 * pagination. L'aperçu ({@link #apercu}) applique les pondérations reçues sans
 * aucune écriture.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommandationService {

    public static final int TAILLE_MIN = 1;
    public static final int TAILLE_MAX = 50;

    private static final MoteurRecommandation MOTEUR = new MoteurRecommandation();

    private final QuestionnaireService questionnaireService;
    private final PonderationService ponderationService;
    private final ProfilClient profilClient;
    private final CatalogueClient catalogueClient;

    /**
     * Classe les filières du catalogue pour le compte connecté avec ses
     * pondérations enregistrées (ou les défauts).
     */
    public RecommandationResponse recommander(UUID userId, int page, int size) {
        verifierPagination(page, size);
        ReponsesQuestionnaire reponses = questionnaireService.derniereReponses(userId);
        PonderationDto ponderationDto = ponderationService.lire(userId);
        Ponderation ponderation = new Ponderation(
                ponderationDto.academique(),
                ponderationDto.domaine(),
                ponderationDto.contraintes(),
                ponderationDto.objectifs(),
                ponderationDto.alternance()
        );
        return calculer(userId, "classement", page, size, reponses, ponderation, ponderationDto);
    }

    /**
     * Même classement que {@link #recommander}, avec les pondérations fournies
     * dans le corps de la requête, sans lecture ni écriture des pondérations
     * enregistrées.
     */
    public RecommandationResponse apercu(UUID userId, int page, int size, PonderationRequest requete) {
        verifierPagination(page, size);
        Ponderation ponderation = PonderationService.convertir(requete);
        ReponsesQuestionnaire reponses = questionnaireService.derniereReponses(userId);
        PonderationDto ponderationDto = PonderationDto.depuis(ponderation, true);
        return calculer(userId, "apercu", page, size, reponses, ponderation, ponderationDto);
    }

    private RecommandationResponse calculer(
            UUID userId,
            String mode,
            int page,
            int size,
            ReponsesQuestionnaire reponses,
            Ponderation ponderation,
            PonderationDto ponderationDto
    ) {
        long debutCalcul = System.nanoTime();
        Optional<ProfilDto> profil = chargerProfil();
        Optional<ResumeAcademiqueDto> resume = chargerResume();
        List<FiliereReferenceDto> filieres = catalogueClient.filieresReference();
        List<ScoreFiliere> scores = MOTEUR.calculer(
                reponses,
                profil,
                resume,
                filieres == null ? List.of() : filieres,
                ponderation
        );

        int total = scores.size();
        long debut = (long) page * size;
        List<RecommandationFiliereDto> items;
        if (debut >= total) {
            items = List.of();
        } else {
            int depuis = (int) debut;
            int jusqua = (int) Math.min(total, debut + size);
            items = scores.subList(depuis, jusqua).stream()
                    .map(RecommandationFiliereDto::depuis)
                    .toList();
        }
        log.info("Recommandations calculées (userId={}, mode={}, filieres={}, page={}, size={}, dureeMs={})",
                userId, mode, total, page, size, (System.nanoTime() - debutCalcul) / 1_000_000);
        return new RecommandationResponse(
                Instant.now(),
                MoteurRecommandation.profilUtilise(profil),
                ponderationDto,
                page,
                size,
                total,
                items,
                MoteurRecommandation.criteresNonEvaluables()
        );
    }

    private Optional<ProfilDto> chargerProfil() {
        try {
            Optional<ProfilDto> profil = profilClient.obtenirProfil();
            return profil == null ? Optional.empty() : profil;
        } catch (RuntimeException e) {
            log.warn("profile-service indisponible ({}). Repli sur la moyenne déclarée du questionnaire.",
                    e.toString());
            return Optional.empty();
        }
    }

    private Optional<ResumeAcademiqueDto> chargerResume() {
        try {
            Optional<ResumeAcademiqueDto> resume = profilClient.obtenirResumeAcademique();
            return resume == null ? Optional.empty() : resume;
        } catch (RuntimeException e) {
            log.warn("Relevé académique indisponible ({}). Repli sur les matières déclarées.",
                    e.toString());
            return Optional.empty();
        }
    }

    private static void verifierPagination(int page, int size) {
        if (page < 0) {
            throw new PaginationInvalideException("Le numéro de page doit être supérieur ou égal à 0");
        }
        if (size < TAILLE_MIN || size > TAILLE_MAX) {
            throw new PaginationInvalideException(
                    "La taille de page doit être comprise entre " + TAILLE_MIN + " et " + TAILLE_MAX);
        }
    }
}
