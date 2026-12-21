package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.entity.PonderationUtilisateur;
import com.micro.service.recommendationservice.exception.PonderationInvalideException;
import com.micro.service.recommendationservice.repository.PonderationUtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PonderationServiceTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID AUTRE = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final Instant ANCIENNE_DATE = Instant.parse("2025-01-01T00:00:00Z");

    @Mock
    private PonderationUtilisateurRepository repository;

    private PonderationService service;

    @BeforeEach
    void setUp() {
        service = new PonderationService(repository);
    }

    // --- Lecture -------------------------------------------------------------

    @Test
    void lire_sans_ligne_renvoie_les_defauts_non_personnalises() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());

        PonderationDto dto = service.lire(ETUDIANT);

        assertThat(dto.academique()).isEqualTo(30);
        assertThat(dto.domaine()).isEqualTo(25);
        assertThat(dto.contraintes()).isEqualTo(20);
        assertThat(dto.objectifs()).isEqualTo(15);
        assertThat(dto.alternance()).isEqualTo(10);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("30");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("25");
        assertThat(dto.poidsEffectifs().contraintes()).isEqualByComparingTo("20");
        assertThat(dto.poidsEffectifs().objectifs()).isEqualByComparingTo("15");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("10");
        assertThat(dto.personnalisee()).isFalse();
    }

    @Test
    void lire_avec_ligne_renvoie_valeurs_stockees_normalisees_et_personnalisees() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.of(entite(ETUDIANT, 40, 30, 20, 5, 5, ANCIENNE_DATE)));

        PonderationDto dto = service.lire(ETUDIANT);

        assertThat(dto.academique()).isEqualTo(40);
        assertThat(dto.domaine()).isEqualTo(30);
        assertThat(dto.contraintes()).isEqualTo(20);
        assertThat(dto.objectifs()).isEqualTo(5);
        assertThat(dto.alternance()).isEqualTo(5);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("40");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("30");
        assertThat(dto.poidsEffectifs().contraintes()).isEqualByComparingTo("20");
        assertThat(dto.poidsEffectifs().objectifs()).isEqualByComparingTo("5");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("5");
        assertThat(dto.personnalisee()).isTrue();
    }

    @Test
    void lire_normalise_des_poids_dont_la_somme_n_est_pas_100() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.of(entite(ETUDIANT, 1, 2, 3, 4, 10, ANCIENNE_DATE)));

        PonderationDto dto = service.lire(ETUDIANT);

        assertThat(dto.academique()).isEqualTo(1);
        assertThat(dto.domaine()).isEqualTo(2);
        assertThat(dto.contraintes()).isEqualTo(3);
        assertThat(dto.objectifs()).isEqualTo(4);
        assertThat(dto.alternance()).isEqualTo(10);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("5");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("10");
        assertThat(dto.poidsEffectifs().contraintes()).isEqualByComparingTo("15");
        assertThat(dto.poidsEffectifs().objectifs()).isEqualByComparingTo("20");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("50");
    }

    @Test
    void lire_avec_somme_nulle_renvoie_les_poids_effectifs_par_defaut() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.of(entite(ETUDIANT, 0, 0, 0, 0, 0, ANCIENNE_DATE)));

        PonderationDto dto = service.lire(ETUDIANT);

        assertThat(dto.academique()).isZero();
        assertThat(dto.domaine()).isZero();
        assertThat(dto.contraintes()).isZero();
        assertThat(dto.objectifs()).isZero();
        assertThat(dto.alternance()).isZero();
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("30");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("25");
        assertThat(dto.poidsEffectifs().contraintes()).isEqualByComparingTo("20");
        assertThat(dto.poidsEffectifs().objectifs()).isEqualByComparingTo("15");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("10");
        assertThat(dto.personnalisee()).isTrue();
    }

    // --- Enregistrement ------------------------------------------------------

    @Test
    void enregistrer_nouveau_compte_cree_une_ligne_avec_horodatage() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));
        Instant avant = Instant.now();

        PonderationDto dto = service.enregistrer(ETUDIANT, new PonderationRequest(40, 30, 20, 5, 5));

        Instant apres = Instant.now();
        ArgumentCaptor<PonderationUtilisateur> captor = ArgumentCaptor.forClass(PonderationUtilisateur.class);
        verify(repository).save(captor.capture());
        PonderationUtilisateur enregistree = captor.getValue();
        assertThat(enregistree.getUserId()).isEqualTo(ETUDIANT);
        assertThat(enregistree.getAcademique()).isEqualTo(40);
        assertThat(enregistree.getDomaine()).isEqualTo(30);
        assertThat(enregistree.getContraintes()).isEqualTo(20);
        assertThat(enregistree.getObjectifs()).isEqualTo(5);
        assertThat(enregistree.getAlternance()).isEqualTo(5);
        assertThat(enregistree.getUpdatedAt()).isAfterOrEqualTo(avant).isBeforeOrEqualTo(apres);

        assertThat(dto.academique()).isEqualTo(40);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("40");
        assertThat(dto.personnalisee()).isTrue();
    }

    @Test
    void enregistrer_compte_existant_met_a_jour_la_meme_ligne() {
        PonderationUtilisateur existante = entite(ETUDIANT, 30, 25, 20, 15, 10, ANCIENNE_DATE);
        when(repository.findById(ETUDIANT)).thenReturn(Optional.of(existante));
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));

        PonderationDto dto = service.enregistrer(ETUDIANT, new PonderationRequest(50, 10, 20, 15, 5));

        ArgumentCaptor<PonderationUtilisateur> captor = ArgumentCaptor.forClass(PonderationUtilisateur.class);
        verify(repository).save(captor.capture());
        PonderationUtilisateur enregistree = captor.getValue();
        assertThat(enregistree).isSameAs(existante);
        assertThat(enregistree.getUserId()).isEqualTo(ETUDIANT);
        assertThat(enregistree.getAcademique()).isEqualTo(50);
        assertThat(enregistree.getDomaine()).isEqualTo(10);
        assertThat(enregistree.getContraintes()).isEqualTo(20);
        assertThat(enregistree.getObjectifs()).isEqualTo(15);
        assertThat(enregistree.getAlternance()).isEqualTo(5);
        assertThat(enregistree.getUpdatedAt()).isAfter(ANCIENNE_DATE);
        assertThat(dto.academique()).isEqualTo(50);
        assertThat(dto.personnalisee()).isTrue();
    }

    @Test
    void enregistrer_est_idempotent_pour_les_memes_valeurs() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));
        PonderationRequest requete = new PonderationRequest(40, 30, 20, 5, 5);

        PonderationDto premiere = service.enregistrer(ETUDIANT, requete);
        PonderationDto seconde = service.enregistrer(ETUDIANT, requete);

        assertThat(seconde).isEqualTo(premiere);
        verify(repository, times(2)).save(any(PonderationUtilisateur.class));
    }

    @Test
    void enregistrer_deux_comptes_ne_partagent_pas_leurs_ponderations() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.findById(AUTRE)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));

        service.enregistrer(ETUDIANT, new PonderationRequest(40, 30, 20, 5, 5));
        service.enregistrer(AUTRE, new PonderationRequest(10, 10, 10, 10, 60));

        ArgumentCaptor<PonderationUtilisateur> captor = ArgumentCaptor.forClass(PonderationUtilisateur.class);
        verify(repository, times(2)).save(captor.capture());
        List<PonderationUtilisateur> enregistrees = captor.getAllValues();
        assertThat(enregistrees).extracting(PonderationUtilisateur::getUserId)
                .containsExactly(ETUDIANT, AUTRE);
        assertThat(enregistrees.get(0).getAcademique()).isEqualTo(40);
        assertThat(enregistrees.get(1).getAcademique()).isEqualTo(10);

        when(repository.findById(ETUDIANT)).thenReturn(Optional.of(enregistrees.get(0)));
        when(repository.findById(AUTRE)).thenReturn(Optional.of(enregistrees.get(1)));
        assertThat(service.lire(ETUDIANT).academique()).isEqualTo(40);
        assertThat(service.lire(AUTRE).academique()).isEqualTo(10);
        assertThat(service.lire(AUTRE).alternance()).isEqualTo(60);
    }

    @Test
    void enregistrer_stocke_les_valeurs_telles_quelles_sans_normaliser() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));

        PonderationDto dto = service.enregistrer(ETUDIANT, new PonderationRequest(1, 2, 3, 4, 10));

        ArgumentCaptor<PonderationUtilisateur> captor = ArgumentCaptor.forClass(PonderationUtilisateur.class);
        verify(repository).save(captor.capture());
        PonderationUtilisateur enregistree = captor.getValue();
        assertThat(enregistree.getAcademique()).isEqualTo(1);
        assertThat(enregistree.getDomaine()).isEqualTo(2);
        assertThat(enregistree.getContraintes()).isEqualTo(3);
        assertThat(enregistree.getObjectifs()).isEqualTo(4);
        assertThat(enregistree.getAlternance()).isEqualTo(10);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("5");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("50");
    }

    @Test
    void enregistrer_accepte_les_bornes_0_et_100() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));

        PonderationDto dto = service.enregistrer(ETUDIANT, new PonderationRequest(100, 0, 0, 0, 100));

        assertThat(dto.academique()).isEqualTo(100);
        assertThat(dto.alternance()).isEqualTo(100);
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("50");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("0");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("50");
        assertThat(dto.personnalisee()).isTrue();
    }

    @Test
    void enregistrer_somme_nulle_stocke_zeros_et_renvoie_les_defauts_effectifs() {
        when(repository.findById(ETUDIANT)).thenReturn(Optional.empty());
        when(repository.save(any(PonderationUtilisateur.class))).thenAnswer(i -> i.getArgument(0));

        PonderationDto dto = service.enregistrer(ETUDIANT, new PonderationRequest(0, 0, 0, 0, 0));

        ArgumentCaptor<PonderationUtilisateur> captor = ArgumentCaptor.forClass(PonderationUtilisateur.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getAcademique()).isZero();
        assertThat(captor.getValue().getAlternance()).isZero();
        assertThat(dto.academique()).isZero();
        assertThat(dto.poidsEffectifs().academique()).isEqualByComparingTo("30");
        assertThat(dto.poidsEffectifs().domaine()).isEqualByComparingTo("25");
        assertThat(dto.poidsEffectifs().contraintes()).isEqualByComparingTo("20");
        assertThat(dto.poidsEffectifs().objectifs()).isEqualByComparingTo("15");
        assertThat(dto.poidsEffectifs().alternance()).isEqualByComparingTo("10");
        assertThat(dto.personnalisee()).isTrue();
    }

    // --- Bornes --------------------------------------------------------------

    static Stream<Arguments> requetes_invalides() {
        return Stream.of(
                Arguments.of(new PonderationRequest(-1, 25, 20, 15, 10), "academique"),
                Arguments.of(new PonderationRequest(30, 101, 20, 15, 10), "domaine"),
                Arguments.of(new PonderationRequest(30, 25, -5, 15, 10), "contraintes"),
                Arguments.of(new PonderationRequest(30, 25, 20, 101, 10), "objectifs"),
                Arguments.of(new PonderationRequest(30, 25, 20, 15, -1), "alternance"),
                Arguments.of(new PonderationRequest(null, 25, 20, 15, 10), "academique"),
                Arguments.of(new PonderationRequest(30, null, 20, 15, 10), "domaine"),
                Arguments.of(new PonderationRequest(30, 25, null, 15, 10), "contraintes"),
                Arguments.of(new PonderationRequest(30, 25, 20, null, 10), "objectifs"),
                Arguments.of(new PonderationRequest(30, 25, 20, 15, null), "alternance")
        );
    }

    @ParameterizedTest(name = "{1} invalide")
    @MethodSource("requetes_invalides")
    void enregistrer_poids_hors_bornes_ou_absent_rejete_sans_ecrire(PonderationRequest requete, String champ) {
        assertThatThrownBy(() -> service.enregistrer(ETUDIANT, requete))
                .isInstanceOf(PonderationInvalideException.class)
                .satisfies(exception -> {
                    PonderationInvalideException e = (PonderationInvalideException) exception;
                    assertThat(e.getChamps()).containsKey(champ);
                    assertThat(e.getMessage()).contains("invalides");
                });

        verifyNoInteractions(repository);
    }

    @Test
    void enregistrer_plusieurs_champs_invalides_les_signale_tous() {
        PonderationInvalideException exception = org.junit.jupiter.api.Assertions.assertThrows(
                PonderationInvalideException.class,
                () -> service.enregistrer(ETUDIANT, new PonderationRequest(101, -1, null, 15, 10)));

        assertThat(exception.getChamps()).containsOnlyKeys("academique", "domaine", "contraintes");
        assertThat(exception.getChamps().get("academique")).contains("entre 0 et 100");
        assertThat(exception.getChamps().get("domaine")).contains("entre 0 et 100");
        assertThat(exception.getChamps().get("contraintes")).contains("obligatoire");
        verifyNoInteractions(repository);
    }

    @Test
    void enregistrer_requete_nulle_leve_une_exception_sans_ecrire() {
        assertThatThrownBy(() -> service.enregistrer(ETUDIANT, null))
                .isInstanceOf(PonderationInvalideException.class)
                .hasMessage("Les pondérations sont obligatoires");

        verifyNoInteractions(repository);
    }

    private static PonderationUtilisateur entite(
            UUID userId, int academique, int domaine, int contraintes, int objectifs, int alternance,
            Instant updatedAt) {
        PonderationUtilisateur entite = new PonderationUtilisateur();
        entite.setUserId(userId);
        entite.setAcademique(academique);
        entite.setDomaine(domaine);
        entite.setContraintes(contraintes);
        entite.setObjectifs(objectifs);
        entite.setAlternance(alternance);
        entite.setUpdatedAt(updatedAt);
        return entite;
    }
}
