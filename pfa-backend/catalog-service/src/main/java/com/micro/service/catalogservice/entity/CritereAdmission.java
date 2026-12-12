package com.micro.service.catalogservice.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "critere_admission")
@Getter
@Setter
@NoArgsConstructor
public class CritereAdmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formation_id", nullable = false, unique = true)
    private Formation formation;

    private Double moyenneMin;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "critere_matiere_cle",
            joinColumns = @JoinColumn(name = "critere_admission_id")
    )
    @Column(name = "matiere")
    private List<String> matieresCle = new ArrayList<>();
}
