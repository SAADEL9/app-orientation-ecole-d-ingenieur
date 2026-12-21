package com.micro.service.recommendationservice.service;

import com.micro.service.recommendationservice.client.CatalogueClient;
import com.micro.service.recommendationservice.client.ProfilClient;
import com.micro.service.recommendationservice.client.dto.CategorieMatiereCode;
import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.MatiereForteDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.dto.PointAttentionDto;
import com.micro.service.recommendationservice.dto.RecommandationFiliereDto;
import com.micro.service.recommendationservice.dto.RecommandationResponse;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.exception.CatalogueIndisponibleException;
import com.micro.service.recommendationservice.exception.PaginationInvalideException;
import com.micro.service.recommendationservice.exception.PonderationInvalideException;
import com.micro.service.recommendationservice.exception.QuestionnaireAbsentException;
import com.micro.service.recommendationservice.recommandation.CritereScore;
import com.micro.service.recommendationservice.recommandation.PointAttention;
import com.micro.service.recommendationservice.recommandation.Ponderation;
import com.micro.service.recommendationservice.recommandation.PointsAttentionEvaluator;
import com.micro.service.recommendationservice.support.QuestionnaireTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class RecommandationServiceTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Mock
    private QuestionnaireService questionnaireService;

    @Mock
    private PonderationService ponderationService;

    @Mock
    private ProfilClient profilClient;

    @Mock
    private CatalogueClient catalogueClient;

    private RecommandationService service;

    @BeforeEach
    void setUp() {
        service = new RecommandationService(questionnaireService, ponderationService, profilClient, catalogueClient);
    }

    // --- Classement et pagination -------------------------------------------

    @Test
    void recommandations_classeLesFilieresSansDoublonAvecDesRangsGlobaux() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), neufFilieres());
        Instant avant = Instant.now();

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        Instant apres = Instant.now();
        assertThat(response.page()).isZero();
        assertThat(response.size()).isEqualTo(20);
        assertThat(response.total()).isEqualTo(9);
        assertThat(response.items()).hasSize(9);
        assertThat(response.items()).extracting(RecommandationFiliereDto::filiereId)
                .containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
        assertThat(response.items()).extracting(RecommandationFiliereDto::rang)
                .containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9);
        assertThat(response.profilUtilise()).isTrue();
        assertThat(response.calculeLe()).isBetween(avant, apres);
        assertThat(response.ponderation().personnalisee()).isFalse();
        assertThat(response.criteresNonEvaluables()).hasSize(4);

        // Moyenne du profil 16,00 : les six filières au seuil <= 16 sont admissibles.
        assertThat(response.items().subList(0, 6))
                .allSatisfy(ligne -> assertThat(ligne.admissible()).isTrue());
        assertThat(response.items().subList(6, 9))
                .allSatisfy(ligne -> assertThat(ligne.admissible()).isFalse());
        for (int i = 0; i < 5; i++) {
            assertThat(response.items().get(i).score())
                    .isGreaterThanOrEqualTo(response.items().get(i + 1).score());
        }
        for (int i = 6; i < 8; i++) {
            assertThat(response.items().get(i).score())
                    .isGreaterThanOrEqualTo(response.items().get(i + 1).score());
        }

        RecommandationFiliereDto premiere = response.items().get(0);
        assertThat(premiere.filiereNom()).startsWith("Filière ");
        assertThat(premiere.ecole().nom()).isEqualTo("École Atlas");
        assertThat(premiere.ecole().statut()).isEqualTo(StatutEcoleCode.PRIVE);
        assertThat(premiere.ecole().ville()).isEqualTo("Casablanca");
        assertThat(premiere.ecole().typeConcours()).isEqualTo("Concours");
        assertThat(premiere.ecole().fraisScolaire()).isEqualTo(45_000);
        assertThat(premiere.domaines()).containsExactly(DomaineCode.DEV);
        assertThat(premiere.formation()).isNotNull();
        assertThat(premiere.formation().nom()).startsWith("Formation ");
        assertThat(premiere.formation().niveau()).isEqualTo("Cycle ingénieur");
        assertThat(premiere.formation().duree()).isEqualTo(5);
        assertThat(premiere.conditionsAcces().typeConcours()).isEqualTo("Concours");
        assertThat(premiere.conditionsAcces().fraisScolaire()).isEqualTo(45_000);
        assertThat(premiere.conditionsAcces().statut()).isEqualTo(StatutEcoleCode.PRIVE);
        assertThat(premiere.conditionsAcces().ville()).isEqualTo("Casablanca");
        assertThat(premiere.conditionsAcces().niveau()).isEqualTo("Cycle ingénieur");
        assertThat(premiere.conditionsAcces().duree()).isEqualTo(5);
        assertThat(premiere.criteres()).hasSize(5);
        assertThat(premiere.criteres()).extracting(CritereScore::cle)
                .containsExactly("academique", "domaine", "contraintes", "objectifs", "alternance");
        assertThat(premiere.pointsAttention()).isNotEmpty();
        assertThat(premiere.pointsAttention()).extracting(PointAttentionDto::code)
                .contains(PointsAttentionEvaluator.CODE_ADMISSION_SUR_CONCOURS);

        verify(questionnaireService).derniereReponses(ETUDIANT);
        verify(ponderationService).lire(ETUDIANT);
        verify(profilClient).obtenirProfil();
        verify(profilClient).obtenirResumeAcademique();
        verify(catalogueClient, times(1)).filieresReference();
    }

    @Test
    void recommandations_size5Page1_renvoieLesRangs6A9() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), neufFilieres());

        RecommandationResponse complet = service.recommander(ETUDIANT, 0, 50);
        RecommandationResponse page1 = service.recommander(ETUDIANT, 1, 5);

        assertThat(page1.page()).isEqualTo(1);
        assertThat(page1.size()).isEqualTo(5);
        assertThat(page1.total()).isEqualTo(9);
        assertThat(page1.items()).hasSize(4);
        assertThat(page1.items()).extracting(RecommandationFiliereDto::rang).containsExactly(6, 7, 8, 9);
        assertThat(page1.items()).extracting(RecommandationFiliereDto::filiereId)
                .containsExactlyElementsOf(complet.items().subList(5, 9).stream()
                        .map(RecommandationFiliereDto::filiereId).toList());
    }

    @Test
    void recommandations_pageAuDelaDeLaDerniere_renvoieDesItemsVidesEtLeTotal() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), neufFilieres());

        RecommandationResponse response = service.recommander(ETUDIANT, 2, 5);

        assertThat(response.page()).isEqualTo(2);
        assertThat(response.size()).isEqualTo(5);
        assertThat(response.total()).isEqualTo(9);
        assertThat(response.items()).isEmpty();
        assertThat(response.criteresNonEvaluables()).hasSize(4);
    }

    @Test
    void recommandations_catalogueVide_renvoieUnClassementVide() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.empty(), Optional.empty(), List.of());

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.total()).isZero();
        assertThat(response.items()).isEmpty();
        assertThat(response.criteresNonEvaluables()).hasSize(4);
    }

    @Test
    void recommandations_uneFiliereSansFormation_restePresenteAvecFormationNulle() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto sansFormation = new FiliereReferenceDto(9L, "Filière vide", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV), List.of());
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), List.of(sansFormation));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.items()).hasSize(1);
        RecommandationFiliereDto ligne = response.items().get(0);
        assertThat(ligne.formation()).isNull();
        assertThat(ligne.admissible()).isFalse();
        assertThat(ligne.rang()).isEqualTo(1);
        assertThat(ligne.conditionsAcces().moyenneMin()).isNull();
        assertThat(ligne.conditionsAcces().matieresCle()).isEmpty();
        assertThat(ligne.conditionsAcces().typeConcours()).isEqualTo("Concours");
        assertThat(ligne.conditionsAcces().fraisScolaire()).isEqualTo(45_000);
        assertThat(ligne.criteres().get(0).explication()).contains("Aucune formation n'est proposée");
    }

    // --- Questionnaires, profils et pannes ---------------------------------

    @Test
    void recommandations_sansQuestionnaire_leveQuestionnaireAbsentSansAppelerLesClients() {
        when(questionnaireService.derniereReponses(ETUDIANT))
                .thenThrow(new QuestionnaireAbsentException("Aucun questionnaire n'a été enregistré pour ce compte"));

        assertThatThrownBy(() -> service.recommander(ETUDIANT, 0, 20))
                .isInstanceOf(QuestionnaireAbsentException.class)
                .hasMessage("Aucun questionnaire n'a été enregistré pour ce compte");

        verifyNoInteractions(ponderationService, profilClient, catalogueClient);
    }

    @Test
    void recommandations_profilComplet_utiliseLaMoyenneDuProfil() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.5, false, "Mathématiques"));
        stubs(reponses, Optional.of(profil(true, "17.00")), Optional.empty(), List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.profilUtilise()).isTrue();
        RecommandationFiliereDto ligne = response.items().get(0);
        assertThat(ligne.admissible()).isTrue();
        assertThat(ligne.criteres().get(0).explication()).contains("17,00");
    }

    @Test
    void recommandations_profilIndisponible_degradeSurLaMoyenneDeclaree() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.5, false, "Mathématiques"));
        stubs(reponses, Optional.empty(), Optional.empty(), List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.profilUtilise()).isFalse();
        RecommandationFiliereDto ligne = response.items().get(0);
        assertThat(ligne.admissible()).isFalse();
        assertThat(ligne.criteres().get(0).explication()).contains("14,20");
        assertThat(ligne.pointsAttention()).extracting(PointAttentionDto::code)
                .contains(PointsAttentionEvaluator.CODE_MOYENNE_SOUS_SEUIL,
                        PointsAttentionEvaluator.CODE_PROFIL_INDISPONIBLE);
        assertThat(ligne.pointsAttention())
                .filteredOn(point -> point.code().equals(PointsAttentionEvaluator.CODE_MOYENNE_SOUS_SEUIL))
                .singleElement()
                .satisfies(point -> {
                    assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.BLOQUANT);
                    assertThat(point.message()).contains("14,50");
                });
    }

    @Test
    void recommandations_profilIncomplet_nonUtilise() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.5, false, "Mathématiques"));
        stubs(reponses, Optional.of(profil(false, "17.00")), Optional.empty(), List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.profilUtilise()).isFalse();
        assertThat(response.items().get(0).criteres().get(0).explication()).contains("14,20");
    }

    @Test
    void recommandations_erreurProfil_resteCalculeAvecLaMoyenneDeclaree() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.5, false, "Mathématiques"));
        when(questionnaireService.derniereReponses(ETUDIANT)).thenReturn(reponses);
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(Ponderation.DEFAUTS, false));
        when(profilClient.obtenirProfil()).thenThrow(new IllegalStateException("profile-service down"));
        when(profilClient.obtenirResumeAcademique()).thenThrow(new IllegalStateException("profile-service down"));
        when(catalogueClient.filieresReference()).thenReturn(List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.profilUtilise()).isFalse();
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).admissible()).isFalse();
        assertThat(response.items().get(0).criteres().get(0).explication()).contains("14,20");
    }

    @Test
    void recommandations_resumeAcademique_estTransmisAuMoteur() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Chimie", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.0, false, "Chimie"));
        ResumeAcademiqueDto resume = new ResumeAcademiqueDto(null, null, null, null, null,
                List.of(new MatiereForteDto("PC", "Physique-Chimie", CategorieMatiereCode.PHYSIQUE_CHIMIE,
                        new BigDecimal("14"))));
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.of(resume), List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.items().get(0).criteres().get(0).explication())
                .contains("Toutes les matières clés sont couvertes (1/1)");
        verify(profilClient).obtenirResumeAcademique();
    }

    @Test
    void recommandations_sansResumeAcademique_neCouvrePasLaMatiereCleDuReleve() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        FiliereReferenceDto filiere = filiere(1L, "Chimie", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(11L, "Cycle ingénieur", 14.0, false, "Chimie"));
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), List.of(filiere));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.items().get(0).criteres().get(0).explication())
                .contains("Matières clés couvertes : 0/1");
    }

    @Test
    void recommandations_journaliseUnInfoParCalcul(CapturedOutput output) {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), neufFilieres());

        service.recommander(ETUDIANT, 0, 20);
        service.apercu(ETUDIANT, 0, 5, new PonderationRequest(40, 30, 20, 5, 5));

        assertThat(output.getAll())
                .contains("INFO")
                .contains("Recommandations calculées")
                .contains("userId=" + ETUDIANT)
                .contains("mode=classement")
                .contains("mode=apercu")
                .contains("filieres=9")
                .contains("dureeMs=");
    }

    @Test
    void recommandations_catalogueIndisponible_propageCatalogueIndisponible() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        when(questionnaireService.derniereReponses(ETUDIANT)).thenReturn(reponses);
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(Ponderation.DEFAUTS, false));
        when(profilClient.obtenirProfil()).thenReturn(Optional.empty());
        when(profilClient.obtenirResumeAcademique()).thenReturn(Optional.empty());
        when(catalogueClient.filieresReference())
                .thenThrow(new CatalogueIndisponibleException(new IOException("connexion refusée")));

        assertThatThrownBy(() -> service.recommander(ETUDIANT, 0, 20))
                .isInstanceOf(CatalogueIndisponibleException.class);
    }

    // --- Pondérations et aperçu ---------------------------------------------

    @Test
    void recommandations_utiliseLaPonderationEnregistreeDuCompte() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        List<FiliereReferenceDto> filieres = deuxFilieresDeForceOpposee();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), filieres);
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(new Ponderation(100, 0, 0, 0, 0), true));

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.ponderation().personnalisee()).isTrue();
        assertThat(response.ponderation().academique()).isEqualTo(100);
        assertThat(response.items()).extracting(RecommandationFiliereDto::filiereId)
                .containsExactly(1L, 2L);
        assertThat(response.items().get(0).score()).isEqualTo(91);
        verify(ponderationService).lire(ETUDIANT);
    }

    @Test
    void recommandations_parDefaut_classeLaMeilleureAffiniteEnPremier() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubs(reponses, Optional.of(profil(true, "16.00")), Optional.empty(), deuxFilieresDeForceOpposee());

        RecommandationResponse response = service.recommander(ETUDIANT, 0, 20);

        assertThat(response.items()).extracting(RecommandationFiliereDto::filiereId)
                .containsExactly(2L, 1L);
        assertThat(response.items().get(0).score()).isEqualTo(95);
        assertThat(response.items().get(1).score()).isEqualTo(59);
    }

    @Test
    void apercu_utiliseLesPonderationsDuCorps_sansLireNiEcrireCellesDuCompte() {
        ReponsesQuestionnaire reponses = QuestionnaireTestData.reponsesValides();
        stubsHorsPonderation(reponses, Optional.of(profil(true, "16.00")), Optional.empty(),
                deuxFilieresDeForceOpposee());

        RecommandationResponse response = service.apercu(ETUDIANT, 0, 20,
                new PonderationRequest(100, 0, 0, 0, 0));

        assertThat(response.ponderation().academique()).isEqualTo(100);
        assertThat(response.ponderation().personnalisee()).isTrue();
        assertThat(response.ponderation().poidsEffectifs().academique()).isEqualByComparingTo("100");
        assertThat(response.items()).extracting(RecommandationFiliereDto::filiereId)
                .containsExactly(1L, 2L);
        assertThat(response.items().get(0).score()).isEqualTo(91);
        assertThat(response.items().get(1).score()).isEqualTo(82);
        assertThat(response.items().get(0).criteres().get(0).poids()).isEqualTo(100);
        assertThat(response.profilUtilise()).isTrue();
        verifyNoInteractions(ponderationService);
        verify(catalogueClient, times(1)).filieresReference();
    }

    @Test
    void apercu_ponderationInvalide_rejetteAvantTouteLecture() {
        assertThatThrownBy(() -> service.apercu(ETUDIANT, 0, 20,
                new PonderationRequest(-1, 25, 20, 15, 10)))
                .isInstanceOf(PonderationInvalideException.class)
                .satisfies(exception -> assertThat(((PonderationInvalideException) exception).getChamps())
                        .containsKey("academique"));

        assertThatThrownBy(() -> service.apercu(ETUDIANT, 0, 20, null))
                .isInstanceOf(PonderationInvalideException.class)
                .hasMessage("Les pondérations sont obligatoires");

        verifyNoInteractions(questionnaireService, ponderationService, profilClient, catalogueClient);
    }

    @Test
    void apercu_sansQuestionnaire_leveQuestionnaireAbsentSansAppelerProfilNiCatalogue() {
        when(questionnaireService.derniereReponses(ETUDIANT))
                .thenThrow(new QuestionnaireAbsentException("Aucun questionnaire n'a été enregistré pour ce compte"));

        assertThatThrownBy(() -> service.apercu(ETUDIANT, 0, 20,
                new PonderationRequest(40, 30, 20, 5, 5)))
                .isInstanceOf(QuestionnaireAbsentException.class);

        verifyNoInteractions(ponderationService, profilClient, catalogueClient);
    }

    @Test
    void recommandations_paginationInvalide_rejetteAvantTouteLecture() {
        assertThatThrownBy(() -> service.recommander(ETUDIANT, -1, 20))
                .isInstanceOf(PaginationInvalideException.class)
                .hasMessageContaining("page");
        assertThatThrownBy(() -> service.recommander(ETUDIANT, 0, 0))
                .isInstanceOf(PaginationInvalideException.class)
                .hasMessageContaining("1 et 50");
        assertThatThrownBy(() -> service.recommander(ETUDIANT, 0, 51))
                .isInstanceOf(PaginationInvalideException.class)
                .hasMessageContaining("1 et 50");

        verifyNoInteractions(questionnaireService, ponderationService, profilClient, catalogueClient);
    }

    @Test
    void apercu_paginationInvalide_rejetteAvantLaValidationDesPoids() {
        assertThatThrownBy(() -> service.apercu(ETUDIANT, -1, 20,
                new PonderationRequest(-1, 25, 20, 15, 10)))
                .isInstanceOf(PaginationInvalideException.class);

        verifyNoInteractions(questionnaireService, ponderationService, profilClient, catalogueClient);
    }

    // --- Fixtures ------------------------------------------------------------

    private void stubs(
            ReponsesQuestionnaire reponses,
            Optional<ProfilDto> profil,
            Optional<ResumeAcademiqueDto> resume,
            List<FiliereReferenceDto> filieres
    ) {
        stubsHorsPonderation(reponses, profil, resume, filieres);
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(Ponderation.DEFAUTS, false));
    }

    private void stubsHorsPonderation(
            ReponsesQuestionnaire reponses,
            Optional<ProfilDto> profil,
            Optional<ResumeAcademiqueDto> resume,
            List<FiliereReferenceDto> filieres
    ) {
        when(questionnaireService.derniereReponses(ETUDIANT)).thenReturn(reponses);
        when(profilClient.obtenirProfil()).thenReturn(profil);
        when(profilClient.obtenirResumeAcademique()).thenReturn(resume);
        when(catalogueClient.filieresReference()).thenReturn(filieres);
    }

    private static ProfilDto profil(boolean complet, String moyenne) {
        return new ProfilDto("Bachelier", "SM-A", 2025, "Bien", null, null, null,
                new BigDecimal(moyenne), "Casablanca", complet, Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static EcoleDto ecolePriveeCasablanca() {
        return new EcoleDto(1L, "École Atlas", StatutEcoleCode.PRIVE, "Casablanca", "Concours", 45_000);
    }

    private static CritereDto critere(Double seuil, String... matieres) {
        return new CritereDto(seuil, List.of(matieres));
    }

    private static FormationDto formation(
            Long id, String nom, Double seuil, Boolean alternance, String... matieres) {
        return new FormationDto(id, nom, "Cycle ingénieur", 5, "Description",
                critere(seuil, matieres), alternance);
    }

    private static FiliereReferenceDto filiere(
            Long id, String nom, EcoleDto ecole, List<DomaineCode> domaines, FormationDto... formations) {
        return new FiliereReferenceDto(id, nom, ecole, domaines, List.of(formations));
    }

    private static List<FiliereReferenceDto> neufFilieres() {
        double[] seuils = {13.0, 14.0, 15.0, 16.0, 17.0, 12.0, 18.0, 11.0, 19.0};
        List<FiliereReferenceDto> filieres = new ArrayList<>();
        for (int i = 0; i < seuils.length; i++) {
            long id = i + 1L;
            filieres.add(filiere(id, "Filière " + id, ecolePriveeCasablanca(), List.of(DomaineCode.DEV),
                    formation(100L + id, "Formation " + id, seuils[i], i % 3 == 0,
                            "Mathématiques", "Physique")));
        }
        return filieres;
    }

    private static List<FiliereReferenceDto> deuxFilieresDeForceOpposee() {
        FiliereReferenceDto academique = filiere(1L, "Académique", ecolePriveeCasablanca(),
                List.of(DomaineCode.IA),
                formation(11L, "Formation A", 10.0, false, "Mathématiques", "Physique"));
        FiliereReferenceDto domaine = filiere(2L, "Domaine", ecolePriveeCasablanca(),
                List.of(DomaineCode.DEV),
                formation(12L, "Formation B", 15.0, true, "Mathématiques", "Physique"));
        return List.of(academique, domaine);
    }
}
