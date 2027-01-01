package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.EcoleAdminRequest;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.EcoleRepository;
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
class EcoleAdminServiceTest {

    @Mock
    private EcoleRepository ecoleRepository;

    @InjectMocks
    private EcoleAdminService service;

    @Test
    void creer_nettoieLesChampsEtRetourneLeDetail() {
        when(ecoleRepository.save(any(EcoleIngenieur.class))).thenAnswer(invocation -> {
            EcoleIngenieur ecole = invocation.getArgument(0);
            ecole.setId(42L);
            return ecole;
        });
        EcoleAdminRequest requete = new EcoleAdminRequest(
                "  ENSIAS  ", StatutEcole.PUBLIC, "  Rabat  ", "  Concours  ", 12_000);

        EcoleDetail detail = service.creer(requete, "admin-1");

        assertThat(detail.id()).isEqualTo(42L);
        assertThat(detail.nom()).isEqualTo("ENSIAS");
        assertThat(detail.statut()).isEqualTo(StatutEcole.PUBLIC);
        assertThat(detail.ville()).isEqualTo("Rabat");
        assertThat(detail.typeConcours()).isEqualTo("Concours");
        assertThat(detail.fraisScolaire()).isEqualTo(12_000);
        assertThat(detail.filieres()).isEmpty();

        ArgumentCaptor<EcoleIngenieur> capteur = ArgumentCaptor.forClass(EcoleIngenieur.class);
        verify(ecoleRepository).save(capteur.capture());
        assertThat(capteur.getValue().getNom()).isEqualTo("ENSIAS");
        assertThat(capteur.getValue().getVille()).isEqualTo("Rabat");
    }

    @Test
    void creer_typeConcoursVide_devientNull() {
        when(ecoleRepository.save(any(EcoleIngenieur.class))).thenAnswer(invocation -> {
            EcoleIngenieur ecole = invocation.getArgument(0);
            ecole.setId(7L);
            return ecole;
        });
        EcoleAdminRequest requete = new EcoleAdminRequest(
                "EMSI", StatutEcole.PRIVE, "Casablanca", "   ", null);

        EcoleDetail detail = service.creer(requete, "admin-1");

        assertThat(detail.typeConcours()).isNull();
        assertThat(detail.fraisScolaire()).isNull();
    }

    @Test
    void modifier_ecoleExistante_metAJourLesChamps() {
        EcoleIngenieur existante = ecole(3L, "Ancien nom", StatutEcole.PRIVE, "Fès");
        existante.setFilieres(new ArrayList<>(List.of(new Filiere())));
        when(ecoleRepository.findWithFilieresById(3L)).thenReturn(Optional.of(existante));
        when(ecoleRepository.save(existante)).thenReturn(existante);
        EcoleAdminRequest requete = new EcoleAdminRequest(
                "Nouveau nom", StatutEcole.PUBLIC, "Rabat", "Dossier", 0);

        EcoleDetail detail = service.modifier(3L, requete, "admin-1");

        assertThat(detail.id()).isEqualTo(3L);
        assertThat(detail.nom()).isEqualTo("Nouveau nom");
        assertThat(detail.statut()).isEqualTo(StatutEcole.PUBLIC);
        assertThat(detail.ville()).isEqualTo("Rabat");
        assertThat(detail.typeConcours()).isEqualTo("Dossier");
        assertThat(detail.fraisScolaire()).isZero();
        assertThat(detail.filieres()).hasSize(1);
        verify(ecoleRepository).save(existante);
    }

    @Test
    void modifier_ecoleInconnue_leveRessourceIntrouvable() {
        when(ecoleRepository.findWithFilieresById(99L)).thenReturn(Optional.empty());
        EcoleAdminRequest requete = new EcoleAdminRequest("X", StatutEcole.PUBLIC, "Rabat", null, null);

        assertThatThrownBy(() -> service.modifier(99L, requete, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("99");
        verify(ecoleRepository, never()).save(any());
    }

    @Test
    void supprimer_ecoleAvecFilieres_refuseEnConflit() {
        EcoleIngenieur ecole = ecole(5L, "ENSIAS", StatutEcole.PUBLIC, "Rabat");
        ecole.setFilieres(new ArrayList<>(List.of(new Filiere(), new Filiere())));
        when(ecoleRepository.findWithFilieresById(5L)).thenReturn(Optional.of(ecole));

        assertThatThrownBy(() -> service.supprimer(5L, "admin-1"))
                .isInstanceOf(ConflitCatalogueException.class)
                .satisfies(exception -> {
                    ConflitCatalogueException conflit = (ConflitCatalogueException) exception;
                    assertThat(conflit.getCode()).isEqualTo("ECOLE_NON_VIDE");
                    assertThat(conflit.getMessage()).contains("2");
                });
        verify(ecoleRepository, never()).delete(any(EcoleIngenieur.class));
    }

    @Test
    void supprimer_ecoleSansFiliere_supprime() {
        EcoleIngenieur ecole = ecole(6L, "ISCAE", StatutEcole.PUBLIC, "Casablanca");
        when(ecoleRepository.findWithFilieresById(6L)).thenReturn(Optional.of(ecole));

        service.supprimer(6L, "admin-1");

        verify(ecoleRepository).delete(ecole);
    }

    @Test
    void supprimer_ecoleInconnue_leveRessourceIntrouvable() {
        when(ecoleRepository.findWithFilieresById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimer(404L, "admin-1"))
                .isInstanceOf(RessourceIntrouvableException.class);
        verify(ecoleRepository, never()).delete(any(EcoleIngenieur.class));
    }

    private static EcoleIngenieur ecole(Long id, String nom, StatutEcole statut, String ville) {
        EcoleIngenieur ecole = new EcoleIngenieur();
        ecole.setId(id);
        ecole.setNom(nom);
        ecole.setStatut(statut);
        ecole.setVille(ville);
        return ecole;
    }
}
