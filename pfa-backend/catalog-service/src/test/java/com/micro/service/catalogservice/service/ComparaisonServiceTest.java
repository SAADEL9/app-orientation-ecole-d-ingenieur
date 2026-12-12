package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.ComparaisonEcolesResponse;
import com.micro.service.catalogservice.dto.ComparaisonFilieresResponse;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ComparaisonInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComparaisonServiceTest {

    @Mock
    private EcoleRepository ecoleRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private ComparaisonService comparaisonService;

    @Test
    void comparerEcoles_deuxIdentifiants_respecteLOrdreDemande() {
        EcoleIngenieur emsi = CatalogTestData.ecoleComplete();
        emsi.setId(1L);
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        ensa.setId(2L);
        CatalogTestData.ajouterFiliere(ensa, "Génie civil");
        // Le repository renvoie un ordre arbitraire : le service doit réordonner.
        when(ecoleRepository.findWithFilieresByIdIn(List.of(2L, 1L))).thenReturn(List.of(emsi, ensa));

        ComparaisonEcolesResponse response = comparaisonService.comparerEcoles(List.of(2L, 1L));

        assertThat(response.ecoles()).extracting(EcoleDetail::nom).containsExactly("ENSA", "EMSI");
    }

    @Test
    void comparerEcoles_troisIdentifiants_retourneLesTrois() {
        EcoleIngenieur emsi = CatalogTestData.ecoleComplete();
        emsi.setId(1L);
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        ensa.setId(2L);
        EcoleIngenieur fst = CatalogTestData.ecole("FST", StatutEcole.PUBLIC, "Fès", "Dossier", 3000);
        fst.setId(3L);
        when(ecoleRepository.findWithFilieresByIdIn(List.of(1L, 2L, 3L)))
                .thenReturn(List.of(emsi, ensa, fst));

        ComparaisonEcolesResponse response = comparaisonService.comparerEcoles(List.of(1L, 2L, 3L));

        assertThat(response.ecoles()).extracting(EcoleDetail::nom)
                .containsExactly("EMSI", "ENSA", "FST");
    }

    @Test
    void comparerEcoles_unSeulIdentifiant_leveComparaisonInvalide() {
        assertThatThrownBy(() -> comparaisonService.comparerEcoles(List.of(1L)))
                .isInstanceOf(ComparaisonInvalideException.class)
                .hasMessageContaining("2 ou 3");

        verifyNoInteractions(ecoleRepository);
    }

    @Test
    void comparerEcoles_quatreIdentifiants_leveComparaisonInvalide() {
        assertThatThrownBy(() -> comparaisonService.comparerEcoles(List.of(1L, 2L, 3L, 4L)))
                .isInstanceOf(ComparaisonInvalideException.class)
                .hasMessageContaining("2 ou 3");

        verifyNoInteractions(ecoleRepository);
    }

    @Test
    void comparerEcoles_doublons_leveComparaisonInvalide() {
        assertThatThrownBy(() -> comparaisonService.comparerEcoles(List.of(1L, 1L)))
                .isInstanceOf(ComparaisonInvalideException.class)
                .hasMessageContaining("distincts");

        verifyNoInteractions(ecoleRepository);
    }

    @Test
    void comparerEcoles_identifiantInconnu_listeLesIdentifiantsAbsents() {
        EcoleIngenieur emsi = CatalogTestData.ecoleComplete();
        emsi.setId(1L);
        when(ecoleRepository.findWithFilieresByIdIn(List.of(1L, 9L))).thenReturn(List.of(emsi));

        assertThatThrownBy(() -> comparaisonService.comparerEcoles(List.of(1L, 9L)))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Écoles introuvables : 9");
    }

    @Test
    void comparerFilieres_deuxIdentifiants_respecteLOrdreDemande() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere informatique = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        informatique.setId(1L);
        Filiere civil = CatalogTestData.ajouterFiliere(ecole, "Génie civil");
        civil.setId(2L);
        when(filiereRepository.findWithEcoleByIdIn(List.of(2L, 1L))).thenReturn(List.of(informatique, civil));

        ComparaisonFilieresResponse response = comparaisonService.comparerFilieres(List.of(2L, 1L));

        assertThat(response.filieres()).extracting(FiliereDetail::nom)
                .containsExactly("Génie civil", "Génie informatique");
    }

    @Test
    void comparerFilieres_troisIdentifiants_retourneLesTrois() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere informatique = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        informatique.setId(1L);
        Filiere civil = CatalogTestData.ajouterFiliere(ecole, "Génie civil");
        civil.setId(2L);
        Filiere mecanique = CatalogTestData.ajouterFiliere(ecole, "Génie mécanique");
        mecanique.setId(3L);
        when(filiereRepository.findWithEcoleByIdIn(List.of(1L, 2L, 3L)))
                .thenReturn(List.of(informatique, civil, mecanique));

        ComparaisonFilieresResponse response = comparaisonService.comparerFilieres(List.of(1L, 2L, 3L));

        assertThat(response.filieres()).extracting(FiliereDetail::nom)
                .containsExactly("Génie informatique", "Génie civil", "Génie mécanique");
    }

    @Test
    void comparerFilieres_identifiantsInconnus_listeTousLesAbsents() {
        when(filiereRepository.findWithEcoleByIdIn(List.of(7L, 8L))).thenReturn(List.of());

        assertThatThrownBy(() -> comparaisonService.comparerFilieres(List.of(7L, 8L)))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Filières introuvables : 7, 8");
    }
}
