package com.micro.service.recommendationservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "questionnaire_submission")
@Getter
@Setter
public class QuestionnaireSubmission {

    /** Version lue pour les soumissions enregistrées avant le versionnage. */
    public static final int VERSION_INITIALE = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Owner of the submission. */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, columnDefinition = "text")
    private String answers;

    /** Version du contrat de questionnaire ; nulle pour les anciennes soumissions. */
    @Column(name = "version")
    private Integer version;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    /**
     * Version exposée par l'API : une soumission antérieure au versionnage
     * (version nulle) est lue comme la version 1.
     */
    public int versionEffective() {
        return version == null ? VERSION_INITIALE : version;
    }
}
