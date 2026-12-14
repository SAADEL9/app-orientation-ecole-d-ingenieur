package com.micro.service.profileservice.service;

import com.micro.service.profileservice.dto.NoteMatiereRequest;
import com.micro.service.profileservice.dto.ReleveNotesDto;
import com.micro.service.profileservice.dto.ReleveNotesRequest;
import com.micro.service.profileservice.entity.NoteMatiere;
import com.micro.service.profileservice.entity.ReleveNotes;
import com.micro.service.profileservice.repository.ReleveNotesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReleveNotesServiceTest {

    @Mock
    private ReleveNotesRepository releveRepository;

    @InjectMocks
    private ReleveNotesService releveService;

    private final UUID utilisateurId = UUID.randomUUID();

    @Test
    void creeUnReleveEtCalculeLaMoyennePonderee() {
        when(releveRepository.findByUtilisateurIdAndAnneeScolaireIgnoreCase(utilisateurId, "1ère année Bac"))
                .thenReturn(Optional.empty());
        when(releveRepository.save(any(ReleveNotes.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReleveNotesDto releve = releveService.enregistrer(utilisateurId, new ReleveNotesRequest(
                " 1ère année Bac ",
                List.of(
                        new NoteMatiereRequest("Maths", new BigDecimal("18.00"), 2),
                        new NoteMatiereRequest("Physique", new BigDecimal("14.00"), 1)
                )
        ));

        ArgumentCaptor<ReleveNotes> captor = ArgumentCaptor.forClass(ReleveNotes.class);
        verify(releveRepository).save(captor.capture());
        ReleveNotes enregistre = captor.getValue();
        assertThat(enregistre.getUtilisateurId()).isEqualTo(utilisateurId);
        assertThat(enregistre.getAnneeScolaire()).isEqualTo("1ère année Bac");
        assertThat(enregistre.getNotes()).hasSize(2);
        assertThat(enregistre.getNotes()).allSatisfy(note -> assertThat(note.getReleve()).isEqualTo(enregistre));
        assertThat(releve.moyenne()).isEqualByComparingTo("16.67");
    }

    @Test
    void remplaceLesNotesDUneAnneeExistante() {
        ReleveNotes existant = releve("1ère année Bac",
                note("Maths", "12.00", 1),
                note("Physique", "10.00", 1));
        when(releveRepository.findByUtilisateurIdAndAnneeScolaireIgnoreCase(utilisateurId, "1ère année Bac"))
                .thenReturn(Optional.of(existant));
        when(releveRepository.save(existant)).thenReturn(existant);

        ReleveNotesDto releve = releveService.enregistrer(utilisateurId, new ReleveNotesRequest(
                "1ère année Bac",
                List.of(new NoteMatiereRequest("Maths", new BigDecimal("20.00"), 3))
        ));

        assertThat(existant.getNotes()).hasSize(1);
        assertThat(releve.moyenne()).isEqualByComparingTo("20.00");
    }

    @Test
    void calculeLaMoyenneGlobaleDeTousLesReleves() {
        ReleveNotes premiere = releve("1ère année Bac",
                note("Maths", "18.00", 2),
                note("Physique", "14.00", 1));
        ReleveNotes deuxieme = releve("2ème année Bac",
                note("Maths", "16.00", 2),
                note("Philo", "12.00", 2));
        when(releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(utilisateurId))
                .thenReturn(List.of(premiere, deuxieme));

        assertThat(releveService.moyenneGlobale(utilisateurId)).isEqualByComparingTo("15.14");
    }

    @Test
    void retourneUneMoyenneNulleSansNote() {
        when(releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(utilisateurId)).thenReturn(List.of());

        assertThat(releveService.moyenneGlobale(utilisateurId)).isNull();
    }

    @Test
    void supprimeUnReleveQuiAppartientAUtilisateur() {
        ReleveNotes releve = releve("1ère année Bac", note("Maths", "15.00", 1));
        UUID releveId = releve.getId();
        when(releveRepository.findByIdAndUtilisateurId(releveId, utilisateurId)).thenReturn(Optional.of(releve));

        releveService.supprimer(utilisateurId, releveId);

        verify(releveRepository).delete(releve);
    }

    @Test
    void refuseDeSupprimerLeReleveDUnAutreEtudiant() {
        UUID releveId = UUID.randomUUID();
        when(releveRepository.findByIdAndUtilisateurId(releveId, utilisateurId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> releveService.supprimer(utilisateurId, releveId))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    private ReleveNotes releve(String annee, NoteMatiere... notes) {
        ReleveNotes releve = new ReleveNotes();
        releve.setId(UUID.randomUUID());
        releve.setUtilisateurId(utilisateurId);
        releve.setAnneeScolaire(annee);
        for (NoteMatiere note : notes) {
            releve.ajouterNote(note);
        }
        return releve;
    }

    private NoteMatiere note(String matiere, String valeur, int coefficient) {
        NoteMatiere note = new NoteMatiere();
        note.setMatiere(matiere);
        note.setNote(new BigDecimal(valeur));
        note.setCoefficient(coefficient);
        return note;
    }
}
