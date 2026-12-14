package com.micro.service.profileservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_profile")
@Getter
@Setter
@NoArgsConstructor
public class StudentProfile {

    @Id
    @Column(name = "utilisateur_id", nullable = false, updatable = false)
    private UUID utilisateurId;

    @Column(nullable = false, length = 100)
    private String niveauEtudes;

    @Column(nullable = false, length = 150)
    private String typeBacOuDiplome;

    @Column(nullable = false, length = 100)
    private String ville;

    private Integer anneeBac;

    @Column(length = 50)
    private String mentionBac;

    @Column(precision = 4, scale = 2)
    private BigDecimal moyenneBac;

    @Column(precision = 4, scale = 2)
    private BigDecimal moyenneExamenRegional;

    @Column(precision = 4, scale = 2)
    private BigDecimal moyenneExamenNational;

    @Column(nullable = false, updatable = false)
    private Instant creeLe;

    @Column(nullable = false)
    private Instant modifieLe;

    @PrePersist
    void avantCreation() {
        Instant maintenant = Instant.now();
        creeLe = maintenant;
        modifieLe = maintenant;
    }

    @PreUpdate
    void avantModification() {
        modifieLe = Instant.now();
    }
}
