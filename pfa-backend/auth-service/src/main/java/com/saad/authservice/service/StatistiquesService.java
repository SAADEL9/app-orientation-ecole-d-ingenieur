package com.saad.authservice.service;

import com.saad.authservice.dto.StatistiquesUtilisateursDto;
import com.saad.authservice.entities.Role;
import com.saad.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Agrégats des comptes utilisateurs pour le tableau de bord administrateur (US34). */
@Service
public class StatistiquesService {

    private static final int FENETRE_COURTE_JOURS = 7;
    private static final int FENETRE_LONGUE_JOURS = 30;

    private final UserRepository users;
    private final Clock clock;

    @Autowired
    public StatistiquesService(UserRepository users) {
        this(users, Clock.systemUTC());
    }

    StatistiquesService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public StatistiquesUtilisateursDto statistiques() {
        Instant maintenant = clock.instant();
        Instant seuil7 = maintenant.minus(FENETRE_COURTE_JOURS, ChronoUnit.DAYS);
        Instant seuil30 = maintenant.minus(FENETRE_LONGUE_JOURS, ChronoUnit.DAYS);
        return new StatistiquesUtilisateursDto(
                users.count(),
                users.countByRole(Role.STUDENT),
                users.countByRole(Role.ADMIN),
                users.countByActif(true),
                users.countByActif(false),
                users.countByCreatedAtAfter(seuil7),
                users.countByCreatedAtAfter(seuil30)
        );
    }
}
