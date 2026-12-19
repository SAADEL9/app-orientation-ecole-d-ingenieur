package com.micro.service.recommendationservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Pondérations personnalisées d'un compte étudiant (US17) : cinq entiers
 * 0–100 stockés tels quels, normalisés au moment du calcul.
 */
@Entity
@Table(name = "ponderation_utilisateur")
@Getter
@Setter
public class PonderationUtilisateur {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false)
    private int academique;

    @Column(nullable = false)
    private int domaine;

    @Column(nullable = false)
    private int contraintes;

    @Column(nullable = false)
    private int objectifs;

    @Column(nullable = false)
    private int alternance;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
