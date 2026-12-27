package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.CritereAdmissionRequest;
import com.micro.service.catalogservice.dto.FormationAdminRequest;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.DemandeInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.CritereAdmissionRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FormationAdminServiceTest {

    @Mock
    private FormationRepository formationRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private CritereAdmissionRepository critereRepository;

    @InjectMocks
    private FormationAdminService service;

    @Test
    void creer_filiereExistante_enregistreLaFormationNettoyee() {
        Filiere filiere = filiere(3L, "Génie informatique");
        when(filiereRepository.findById(3L)).thenReturn(Optional.of(filiere));
        when(formationRepository.save(any(Formation.class))).thenAnswer(invocation -> {
            Formation formation = invocation.getArgument(0);
            formation.setId(11L);
            return formation;
        });
        FormationAdminRequest requete = new FormationAdminRequest(
                "  Cycle ingénieur  ", "  Cycle ingénieur  ", 5, "   ", true);

        FormationDto dto = service.creer(3L, requete, "admin-1");

        assertThat(dto.id()).isEqualTo(11L);
        assertThat(dto.nom()).isEqualTo("Cycle ingénieur");
        assertThat(dto.niveau()).isEqualTo("Cycle ingénieur");
        assertThat(dto.duree()).isEqualTo(5);
        assertThat(dto.description()).isNull();
        assertThat(dto.alternance()).isTrue();
        assertThat(dto.critere()).isNull();

        ArgumentCaptor<Formation> capteur = ArgumentCaptor.forClass(Formation.class);
        verify(formationRepository).save(capteur.capture());
        assertThat(capteur.getValue().getFiliere()).isSameAs(filiere);
    }

    @Test
    void creer_filiereInconnue_leveRessourceIntrouvable() {
        when(filiereRepository.findById(99L)).thenReturn(Optional.empty());
        FormationAdminRequest requete = new FormationAdminRequest("Cycle ingénieur", null, null, null, null);

        assertThatThrownBy(() -> service.creer(99L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("99");
        verify(formationRepository, never()).save(any());
    }

    @Test
    void modifier_formationExistante_metAJourLesChamps() {
        Formation existante = formation(7L, "Ancien nom");
        when(formationRepository.findById(7L)).thenReturn(Optional.of(existante));
        when(formationRepository.save(existante)).thenReturn(existante);
        FormationAdminRequest requete = new FormationAdminRequest(
                "Nouveau nom", "Bac+3", 2, "Description", false);

        FormationDto dto = service.modifier(7L, requete, "admin-1");

        assertThat(dto.id()).isEqualTo(7L);
        assertThat(dto.nom()).isEqualTo("Nouveau nom");
        assertThat(dto.niveau()).isEqualTo("Bac+3");
        assertThat(dto.duree()).isEqualTo(2);
        assertThat(dto.description()).isEqualTo("Description");
        assertThat(dto.alternance()).isFalse();
        verify(formationRepository).save(existante);
    }

    @Test
    void modifier_formationInconnue_leveRessourceIntrouvable() {
        when(formationRepository.findById(404L)).thenReturn(Optional.empty());
        FormationAdminRequest requete = new FormationAdminRequest("X", null, null, null, null);

        assertThatThrownBy(() -> service.modifier(404L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("404");
        verify(formationRepository, never()).save(any());
    }

    @Test
    void supprimer_formationExistante_supprime() {
        Formation existante = formation(9L, "Cycle ingénieur");
        when(formationRepository.findById(9L)).thenReturn(Optional.of(existante));

        service.supprimer(9L, "admin-1");

        verify(formationRepository).delete(existante);
    }

    @Test
    void supprimer_formationInconnue_leveRessourceIntrouvable() {
        when(formationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimer(404L, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class);
        verify(formationRepository, never()).delete(any(Formation.class));
    }

    @Test
    void enregistrerCritere_formationSansCritere_creeLeCritere() {
        Formation formation = formation(5L, "Cycle ingénieur");
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));
        when(critereRepository.save(any(CritereAdmission.class))).thenAnswer(invocation -> {
            CritereAdmission critere = invocation.getArgument(0);
            critere.setId(30L);
            return critere;
        });
        CritereAdmissionRequest requete = new CritereAdmissionRequest(
                13.0, List.of("  Mathématiques ", "Physique", "Informatique"));

        CritereAdmissionDto dto = service.enregistrerCritere(5L, requete, "admin-1");

        assertThat(dto.moyenneMin()).isEqualTo(13.0);
        assertThat(dto.matieresCle()).containsExactly("Mathématiques", "Physique", "Informatique");
        assertThat(formation.getCritere()).isNotNull();
        assertThat(formation.getCritere().getFormation()).isSameAs(formation);

        ArgumentCaptor<CritereAdmission> capteur = ArgumentCaptor.forClass(CritereAdmission.class);
        verify(critereRepository).save(capteur.capture());
        assertThat(capteur.getValue().getMoyenneMin()).isEqualTo(13.0);
        assertThat(capteur.getValue().getMatieresCle()).containsExactly(
                "Mathématiques", "Physique", "Informatique");
    }

    @Test
    void enregistrerCritere_formationAvecCritere_metAJourSansLeRemplacer() {
        Formation formation = formation(5L, "Cycle ingénieur");
        CritereAdmission existant = critere(formation, 11.0, "Mathématiques", "Anglais");
        formation.setCritere(existant);
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));
        when(critereRepository.save(existant)).thenReturn(existant);
        CritereAdmissionRequest requete = new CritereAdmissionRequest(
                14.5, List.of("Physique", "Informatique"));

        CritereAdmissionDto dto = service.enregistrerCritere(5L, requete, "admin-1");

        assertThat(dto.moyenneMin()).isEqualTo(14.5);
        assertThat(dto.matieresCle()).containsExactly("Physique", "Informatique");
        assertThat(formation.getCritere()).isSameAs(existant);
        assertThat(existant.getId()).isEqualTo(30L);
        verify(critereRepository).save(existant);
    }

    @Test
    void enregistrerCritere_matieresVides_retourneUneListeVide() {
        Formation formation = formation(5L, "Cycle ingénieur");
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));
        when(critereRepository.save(any(CritereAdmission.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CritereAdmissionRequest requete = new CritereAdmissionRequest(null, null);

        CritereAdmissionDto dto = service.enregistrerCritere(5L, requete, "admin-1");

        assertThat(dto.moyenneMin()).isNull();
        assertThat(dto.matieresCle()).isEmpty();
    }

    @Test
    void enregistrerCritere_matiereEnDouble_refuseEnDemandeInvalide() {
        Formation formation = formation(5L, "Cycle ingénieur");
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));
        CritereAdmissionRequest requete = new CritereAdmissionRequest(
                12.0, List.of("Mathématiques", " mathématiques "));

        assertThatThrownBy(() -> service.enregistrerCritere(5L, requete, "admin-1"))
                .isInstanceOf(DemandeInvalideException.class)
                .satisfies(exception -> assertThat(((DemandeInvalideException) exception).getCode())
                        .isEqualTo("MATIERE_DUPLIQUEE"));
        verify(critereRepository, never()).save(any());
    }

    @Test
    void enregistrerCritere_formationInconnue_leveRessourceIntrouvable() {
        when(formationRepository.findById(404L)).thenReturn(Optional.empty());
        CritereAdmissionRequest requete = new CritereAdmissionRequest(12.0, List.of("Physique"));

        assertThatThrownBy(() -> service.enregistrerCritere(404L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("404");
        verify(critereRepository, never()).save(any());
    }

    @Test
    void supprimerCritere_critereAbsent_refuseEnCritereIntrouvable() {
        Formation formation = formation(5L, "Cycle ingénieur");
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));

        assertThatThrownBy(() -> service.supprimerCritere(5L, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .satisfies(exception -> assertThat(((RessourceIntrouvableException) exception).getCode())
                        .isEqualTo("CRITERE_INTROUVABLE"));
        verify(critereRepository, never()).delete(any(CritereAdmission.class));
    }

    @Test
    void supprimerCritere_critereExistant_supprimeEtDetacheLaFormation() {
        Formation formation = formation(5L, "Cycle ingénieur");
        CritereAdmission critere = critere(formation, 12.0, "Physique");
        formation.setCritere(critere);
        when(formationRepository.findById(5L)).thenReturn(Optional.of(formation));

        service.supprimerCritere(5L, "admin-1");

        assertThat(formation.getCritere()).isNull();
        verify(critereRepository).delete(critere);
    }

    @Test
    void supprimerCritere_formationInconnue_leveRessourceIntrouvable() {
        when(formationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimerCritere(404L, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class);
        verify(critereRepository, never()).delete(any(CritereAdmission.class));
    }

    private static Filiere filiere(Long id, String nom) {
        EcoleIngenieur ecole = new EcoleIngenieur();
        ecole.setId(1L);
        ecole.setNom("ENSIAS");
        ecole.setStatut(StatutEcole.PUBLIC);
        ecole.setVille("Rabat");
        Filiere filiere = new Filiere();
        filiere.setId(id);
        filiere.setNom(nom);
        filiere.setEcole(ecole);
        return filiere;
    }

    private static Formation formation(Long id, String nom) {
        Formation formation = new Formation();
        formation.setId(id);
        formation.setNom(nom);
        formation.setFiliere(filiere(3L, "Génie informatique"));
        return formation;
    }

    private static CritereAdmission critere(Formation formation, Double moyenneMin, String... matieres) {
        CritereAdmission critere = new CritereAdmission();
        critere.setId(30L);
        critere.setFormation(formation);
        critere.setMoyenneMin(moyenneMin);
        critere.setMatieresCle(new ArrayList<>(List.of(matieres)));
        return critere;
    }
}
