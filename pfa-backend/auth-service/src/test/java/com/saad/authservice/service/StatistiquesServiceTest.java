package com.saad.authservice.service;

import com.saad.authservice.dto.StatistiquesUtilisateursDto;
import com.saad.authservice.entities.Role;
import com.saad.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

    @Mock
    private UserRepository users;

    @Test
    void statistiques_agregeLesCompteursEtLesSeuilsDe7Et30Jours() {
        Clock horloge = Clock.fixed(Instant.parse("2026-03-15T12:00:00Z"), ZoneOffset.UTC);
        when(users.count()).thenReturn(10L);
        when(users.countByRole(Role.STUDENT)).thenReturn(8L);
        when(users.countByRole(Role.ADMIN)).thenReturn(2L);
        when(users.countByActif(true)).thenReturn(7L);
        when(users.countByActif(false)).thenReturn(3L);
        when(users.countByCreatedAtAfter(Instant.parse("2026-03-08T12:00:00Z"))).thenReturn(2L);
        when(users.countByCreatedAtAfter(Instant.parse("2026-02-13T12:00:00Z"))).thenReturn(5L);

        StatistiquesUtilisateursDto dto = new StatistiquesService(users, horloge).statistiques();

        assertThat(dto.totalUtilisateurs()).isEqualTo(10L);
        assertThat(dto.etudiants()).isEqualTo(8L);
        assertThat(dto.admins()).isEqualTo(2L);
        assertThat(dto.comptesActifs()).isEqualTo(7L);
        assertThat(dto.comptesDesactives()).isEqualTo(3L);
        assertThat(dto.nouveaux7Jours()).isEqualTo(2L);
        assertThat(dto.nouveaux30Jours()).isEqualTo(5L);
        verify(users).count();
        verify(users).countByRole(Role.STUDENT);
        verify(users).countByRole(Role.ADMIN);
        verify(users).countByActif(true);
        verify(users).countByActif(false);
        verify(users).countByCreatedAtAfter(Instant.parse("2026-03-08T12:00:00Z"));
        verify(users).countByCreatedAtAfter(Instant.parse("2026-02-13T12:00:00Z"));
        verifyNoMoreInteractions(users);
    }
}
