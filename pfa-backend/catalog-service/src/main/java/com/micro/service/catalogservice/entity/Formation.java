package com.micro.service.catalogservice.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formation")
@Getter
@Setter
@NoArgsConstructor
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String niveau;

    private Integer duree;

    @Column(columnDefinition = "text")
    private String description;

    /**
     * Formation disponible en alternance. Nul lorsque l'information n'est pas
     * renseignée pour la formation.
     */
    private Boolean alternance;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filiere_id", nullable = false)
    private Filiere filiere;

    @OneToOne(mappedBy = "formation", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private CritereAdmission critere;
}
