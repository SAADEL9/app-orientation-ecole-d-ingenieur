package com.micro.service.profileservice.entity;

import com.micro.service.profileservice.catalogue.CategorieMatiere;
import com.micro.service.profileservice.catalogue.TypeEvaluation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "note_matiere")
@Getter
@Setter
@NoArgsConstructor
public class NoteMatiere {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "releve_id", nullable = false)
    private ReleveNotes releve;

    /** Code de la matière dans le catalogue (null pour les anciennes notes libres). */
    @Column(name = "matiere_code", length = 50)
    private String matiereCode;

    @Column(nullable = false, length = 100)
    private String matiere;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal note;

    @Column(name = "note_max", precision = 4, scale = 2)
    private BigDecimal noteMax;

    @Column(nullable = false)
    private Integer coefficient;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_evaluation", length = 30)
    private TypeEvaluation typeEvaluation;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private CategorieMatiere categorie;
}
