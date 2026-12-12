package com.micro.service.catalogservice.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "ecole_ingenieur",
        indexes = {
                @Index(name = "idx_ecole_ingenieur_ville", columnList = "ville"),
                @Index(name = "idx_ecole_ingenieur_statut", columnList = "statut")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EcoleIngenieur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutEcole statut;

    @Column(nullable = false)
    private String ville;

    private String typeConcours;

    private Integer fraisScolaire;

    @OneToMany(mappedBy = "ecole", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Filiere> filieres = new ArrayList<>();
}
