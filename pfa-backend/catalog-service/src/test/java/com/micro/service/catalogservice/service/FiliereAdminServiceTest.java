package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.FiliereAdminRequest;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.DemandeInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FiliereAdminServiceTest {

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private EcoleRepository ecoleRepository;

    @Mock
    private FormationRepository formationRepository;

    @InjectMocks
    private FiliereAdminService service;

    @Test
    void creer_convertitLesCodesDeDomainesEtRetourneLeDetail() {
        EcoleIngenieur ecole = ecole(1L, "ENSIAS");
        when(ecoleRepository.findById(1L)).thenReturn(Optional.of(ecole));
        when(filiereRepository.save(any(Filiere.class))).thenAnswer(invocation -> {
            Filiere filiere = invocation.getArgument(0);
            filiere.setId(20L);
            return filiere;
        });
        FiliereAdminRequest requete = new FiliereAdminRequest(
                "  Génie informatique  ", 1L, List.of("ia", "DATA", "dev", "cyber"));

        FiliereDetail detail = service.creer(requete, "admin-1");

        assertThat(detail.id()).isEqualTo(20L);
        assertThat(detail.nom()).isEqualTo("Génie informatique");
        assertThat(detail.ecole().id()).isEqualTo(1L);
        assertThat(detail.domaines()).containsExactly(
                DomaineFiliere.IA, DomaineFiliere.DATA, DomaineFiliere.DEV, DomaineFiliere.CYBER);
        assertThat(detail.formations()).isEmpty();

        ArgumentCaptor<Filiere> capteur = ArgumentCaptor.forClass(Filiere.class);
        verify(filiereRepository).save(capteur.capture());
        assertThat(capteur.getValue().getNom()).isEqualTo("Génie informatique");
        assertThat(capteur.getValue().getEcole()).isSameAs(ecole);
    }

    @Test
    void creer_ecoleInconnue_leveRessourceIntrouvable() {
        when(ecoleRepository.findById(99L)).thenReturn(Optional.empty());
        FiliereAdminRequest requete = new FiliereAdminRequest("Génie civil", 99L, List.of("genie_civil"));

        assertThatThrownBy(() -> service.creer(requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("99");
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void creer_domaineInconnu_refuseEnDemandeInvalide() {
        EcoleIngenieur ecole = ecole(1L, "ENSIAS");
        when(ecoleRepository.findById(1L)).thenReturn(Optional.of(ecole));
        FiliereAdminRequest requete = new FiliereAdminRequest(
                "Génie quantique", 1L, List.of("ia", "inconnu"));

        assertThatThrownBy(() -> service.creer(requete, "admin-1"))
                .isInstanceOf(DemandeInvalideException.class)
                .satisfies(exception -> {
                    DemandeInvalideException invalide = (DemandeInvalideException) exception;
                    assertThat(invalide.getCode()).isEqualTo("DOMAINE_INVALIDE");
                    assertThat(invalide.getMessage()).contains("inconnu");
                });
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void creer_domaineEnDouble_refuseEnDemandeInvalide() {
        EcoleIngenieur ecole = ecole(1L, "ENSIAS");
        when(ecoleRepository.findById(1L)).thenReturn(Optional.of(ecole));
        FiliereAdminRequest requete = new FiliereAdminRequest(
                "Génie informatique", 1L, List.of("ia", "IA"));

        assertThatThrownBy(() -> service.creer(requete, "admin-1"))
                .isInstanceOf(DemandeInvalideException.class)
                .satisfies(exception -> assertThat(((DemandeInvalideException) exception).getCode())
                        .isEqualTo("DOMAINE_DUPLIQUE"));
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void modifier_filiereExistante_metAJourNomEcoleEtDomaines() {
        EcoleIngenieur ancienneEcole = ecole(1L, "ENSIAS");
        EcoleIngenieur nouvelleEcole = ecole(2L, "INPT");
        Filiere existante = filiere(8L, "Ancien nom", ancienneEcole, Set.of(DomaineFiliere.DEV));
        when(filiereRepository.findWithEcoleById(8L)).thenReturn(Optional.of(existante));
        when(ecoleRepository.findById(2L)).thenReturn(Optional.of(nouvelleEcole));
        when(filiereRepository.save(existante)).thenReturn(existante);
        FiliereAdminRequest requete = new FiliereAdminRequest(
                "Nouveau nom", 2L, List.of("telecoms", "data"));

        FiliereDetail detail = service.modifier(8L, requete, "admin-1");

        assertThat(detail.id()).isEqualTo(8L);
        assertThat(detail.nom()).isEqualTo("Nouveau nom");
        assertThat(detail.ecole().id()).isEqualTo(2L);
        assertThat(detail.domaines()).containsExactly(DomaineFiliere.DATA, DomaineFiliere.TELECOMS);
        assertThat(existante.getDomaines()).containsExactlyInAnyOrder(DomaineFiliere.DATA, DomaineFiliere.TELECOMS);
        verify(filiereRepository).save(existante);
    }

    @Test
    void modifier_filiereInconnue_leveRessourceIntrouvable() {
        when(filiereRepository.findWithEcoleById(404L)).thenReturn(Optional.empty());
        FiliereAdminRequest requete = new FiliereAdminRequest("X", 1L, List.of("ia"));

        assertThatThrownBy(() -> service.modifier(404L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("404");
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void modifier_ecoleInconnue_leveRessourceIntrouvable() {
        Filiere existante = filiere(8L, "Génie informatique", ecole(1L, "ENSIAS"), Set.of(DomaineFiliere.DEV));
        when(filiereRepository.findWithEcoleById(8L)).thenReturn(Optional.of(existante));
        when(ecoleRepository.findById(99L)).thenReturn(Optional.empty());
        FiliereAdminRequest requete = new FiliereAdminRequest("Génie informatique", 99L, List.of("dev"));

        assertThatThrownBy(() -> service.modifier(8L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("99");
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void supprimer_filiereAvecFormations_refuseEnConflit() {
        Filiere existante = filiere(5L, "Génie civil", ecole(1L, "EHTP"), Set.of(DomaineFiliere.GENIE_CIVIL));
        when(filiereRepository.findWithEcoleById(5L)).thenReturn(Optional.of(existante));
        when(formationRepository.countByFiliereId(5L)).thenReturn(2L);

        assertThatThrownBy(() -> service.supprimer(5L, "admin-1"))
                .isInstanceOf(ConflitCatalogueException.class)
                .satisfies(exception -> {
                    ConflitCatalogueException conflit = (ConflitCatalogueException) exception;
                    assertThat(conflit.getCode()).isEqualTo("FILIERE_NON_VIDE");
                    assertThat(conflit.getMessage()).contains("2");
                });
        verify(filiereRepository, never()).delete(any(Filiere.class));
    }

    @Test
    void supprimer_filiereSansFormation_supprime() {
        Filiere existante = filiere(6L, "Génie civil", ecole(1L, "EHTP"), Set.of(DomaineFiliere.GENIE_CIVIL));
        when(filiereRepository.findWithEcoleById(6L)).thenReturn(Optional.of(existante));
        when(formationRepository.countByFiliereId(6L)).thenReturn(0L);

        service.supprimer(6L, "admin-1");

        verify(filiereRepository).delete(existante);
    }

    @Test
    void supprimer_filiereInconnue_leveRessourceIntrouvable() {
        when(filiereRepository.findWithEcoleById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimer(404L, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class);
        verify(filiereRepository, never()).delete(any(Filiere.class));
    }

    private static EcoleIngenieur ecole(Long id, String nom) {
        EcoleIngenieur ecole = new EcoleIngenieur();
        ecole.setId(id);
        ecole.setNom(nom);
        ecole.setStatut(StatutEcole.PUBLIC);
        ecole.setVille("Rabat");
        return ecole;
    }

    private static Filiere filiere(Long id, String nom, EcoleIngenieur ecole, Set<DomaineFiliere> domaines) {
        Filiere filiere = new Filiere();
        filiere.setId(id);
        filiere.setNom(nom);
        filiere.setEcole(ecole);
        filiere.setDomaines(new LinkedHashSet<>(domaines));
        return filiere;
    }
}
