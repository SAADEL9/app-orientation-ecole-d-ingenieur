package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.dto.StatistiquesRecommandationDto;
import com.micro.service.recommendationservice.repository.PonderationUtilisateurRepository;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository soumissions;

    @Mock
    private PonderationUtilisateurRepository ponderations;

    @Test
    void statistiques_agregeLesCompteursEtLesSeuilsDe7Et30Jours() {
        Clock horloge = Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneOffset.UTC);
        when(soumissions.count()).thenReturn(20L);
        when(soumissions.countDistinctUtilisateurs()).thenReturn(12L);
        when(soumissions.countBySubmittedAtGreaterThanEqual(Instant.parse("2026-03-08T12:00:00Z")))
                .thenReturn(3L);
        when(soumissions.countBySubmittedAtGreaterThanEqual(Instant.parse("2026-02-13T12:00:00Z")))
                .thenReturn(9L);
        when(ponderations.count()).thenReturn(4L);
        when(soumissions.findDerniereSoumission())
                .thenReturn(Optional.of(Instant.parse("2026-03-14T09:30:00Z")));

        StatistiquesRecommandationDto dto = new StatistiquesService(soumissions, ponderations, horloge)
                .statistiques();

        assertThat(dto.totalSoumissions()).isEqualTo(20L);
        assertThat(dto.utilisateursAyantSoumis()).isEqualTo(12L);
        assertThat(dto.soumissions7Jours()).isEqualTo(3L);
        assertThat(dto.soumissions30Jours()).isEqualTo(9L);
        assertThat(dto.ponderationsPersonnalisees()).isEqualTo(4L);
        assertThat(dto.derniereSoumission()).isEqualTo(Instant.parse("2026-03-14T09:30:00Z"));
        verify(soumissions).count();
        verify(soumissions).countDistinctUtilisateurs();
        verify(soumissions).countBySubmittedAtGreaterThanEqual(Instant.parse("2026-03-08T12:00:00Z"));
        verify(soumissions).countBySubmittedAtGreaterThanEqual(Instant.parse("2026-02-13T12:00:00Z"));
        verify(soumissions).findDerniereSoumission();
        verify(ponderations).count();
        verifyNoMoreInteractions(soumissions, ponderations);
    }

    @Test
    void statistiques_sansSoumission_retourneDerniereSoumissionNulle() {
        Clock horloge = Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneOffset.UTC);
        when(soumissions.findDerniereSoumission()).thenReturn(Optional.empty());

        StatistiquesRecommandationDto dto = new StatistiquesService(soumissions, ponderations, horloge)
                .statistiques();

        assertThat(dto.totalSoumissions()).isZero();
        assertThat(dto.utilisateursAyantSoumis()).isZero();
        assertThat(dto.soumissions7Jours()).isZero();
        assertThat(dto.soumissions30Jours()).isZero();
        assertThat(dto.ponderationsPersonnalisees()).isZero();
        assertThat(dto.derniereSoumission()).isNull();
    }
}
