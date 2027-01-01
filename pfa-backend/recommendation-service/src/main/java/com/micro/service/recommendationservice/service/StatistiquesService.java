package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.dto.StatistiquesRecommandationDto;
import com.micro.service.recommendationservice.repository.PonderationUtilisateurRepository;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Agrégats de l'activité questionnaire et des pondérations personnalisées (US34). */
@Service
public class StatistiquesService {

    private static final int FENETRE_COURTE_JOURS = 7;
    private static final int FENETRE_LONGUE_JOURS = 30;

    private final QuestionnaireSubmissionRepository soumissions;
    private final PonderationUtilisateurRepository ponderations;
    private final Clock clock;

    @Autowired
    public StatistiquesService(QuestionnaireSubmissionRepository soumissions,
                               PonderationUtilisateurRepository ponderations) {
        this(soumissions, ponderations, Clock.systemUTC());
    }

    StatistiquesService(QuestionnaireSubmissionRepository soumissions,
                        PonderationUtilisateurRepository ponderations,
                        Clock clock) {
        this.soumissions = soumissions;
        this.ponderations = ponderations;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public StatistiquesRecommandationDto statistiques() {
        Instant maintenant = clock.instant();
        Instant seuil7 = maintenant.minus(FENETRE_COURTE_JOURS, ChronoUnit.DAYS);
        Instant seuil30 = maintenant.minus(FENETRE_LONGUE_JOURS, ChronoUnit.DAYS);
        return new StatistiquesRecommandationDto(
                soumissions.count(),
                soumissions.countDistinctUtilisateurs(),
                soumissions.countBySubmittedAtGreaterThanEqual(seuil7),
                soumissions.countBySubmittedAtGreaterThanEqual(seuil30),
                ponderations.count(),
                soumissions.findDerniereSoumission().orElse(null)
        );
    }
}
