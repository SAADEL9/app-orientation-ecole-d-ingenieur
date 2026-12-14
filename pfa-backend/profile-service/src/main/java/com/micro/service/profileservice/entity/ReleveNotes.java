package com.micro.service.profileservice.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "releve_notes",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_releve_notes_utilisateur_annee",
                columnNames = {"utilisateur_id", "annee_scolaire"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class ReleveNotes {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "utilisateur_id", nullable = false, updatable = false)
    private UUID utilisateurId;

    @Column(name = "annee_scolaire", nullable = false, length = 50)
    private String anneeScolaire;

    @Column(name = "filiere_code", length = 50)
    private String filiereCode;

    @OneToMany(mappedBy = "releve", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("matiere ASC")
    private List<NoteMatiere> notes = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant creeLe;

    @Column(nullable = false)
    private Instant modifieLe;

    public void ajouterNote(NoteMatiere note) {
        note.setReleve(this);
        notes.add(note);
    }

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
