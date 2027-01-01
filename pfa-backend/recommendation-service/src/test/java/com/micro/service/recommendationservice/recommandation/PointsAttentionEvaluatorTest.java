package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;
import com.micro.service.recommendationservice.support.QuestionnaireTestData;
import com.micro.service.recommendationservice.support.ReponsesTestBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PointsAttentionEvaluatorTest {

    private static final BigDecimal MOYENNE_PROFIL = new BigDecimal("16.00");

    // --- Fixtures -----------------------------------------------------------

    private static EcoleDto ecole(String ville, StatutEcoleCode statut, String typeConcours, Integer frais) {
        return new EcoleDto(1L, "École test", statut, ville, typeConcours, frais);
    }

    private static EcoleDto ecoleBase() {
        return ecole("Casablanca", StatutEcoleCode.PRIVE, "Dossier", 45_000);
    }

    private static FormationDto formation(Double seuil, Boolean alternance, String... matieres) {
        return new FormationDto(11L, "Cycle ingénieur", "Cycle ingénieur", 5, "Description",
                new CritereDto(seuil, List.of(matieres)), alternance);
    }

    private static FiliereReferenceDto filiere(EcoleDto ecole, List<DomaineCode> domaines, FormationDto formation) {
        return new FiliereReferenceDto(1L, "Génie informatique", ecole, domaines, List.of(formation));
    }

    private static FiliereReferenceDto filiereBase(FormationDto formation) {
        return filiere(ecoleBase(), List.of(DomaineCode.DEV), formation);
    }

    private static ProfilDto profil(boolean complet, String moyenne) {
        return new ProfilDto("Bachelier", "SM-A", 2025, "Bien", null, null, null,
                new BigDecimal(moyenne), "Casablanca", complet, Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static Set<String> famillesFortes(ReponsesQuestionnaire reponses) {
        return SousScoreAcademique.famillesFortes(reponses.matieresFortes(), Optional.empty());
    }

    private static List<PointAttention> evaluer(
            FiliereReferenceDto filiere,
            FormationDto formation,
            ReponsesQuestionnaire reponses
    ) {
        return evaluer(filiere, formation, reponses, MOYENNE_PROFIL, Optional.of(profil(true, "16.00")));
    }

    private static List<PointAttention> evaluer(
            FiliereReferenceDto filiere,
            FormationDto formation,
            ReponsesQuestionnaire reponses,
            BigDecimal moyenne,
            Optional<ProfilDto> profil
    ) {
        return PointsAttentionEvaluator.evaluer(
                filiere, formation, reponses, moyenne, famillesFortes(reponses), profil);
    }

    private static PointAttention unique(List<PointAttention> points) {
        assertThat(points).hasSize(1);
        return points.get(0);
    }

    private static PointAttention point(List<PointAttention> points, String code) {
        return points.stream()
                .filter(p -> p.code().equals(code))
                .findFirst()
                .orElseThrow();
    }

    // --- Un test par code du tableau §4 -------------------------------------

    @Test
    void sans_ecart_le_point_d_attention_est_absent() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides());

        assertThat(points).isEmpty();
    }

    @Test
    void moyenne_sous_seuil_est_bloquante_avec_le_seuil_reel() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(15.0, true, "Mathématiques", "Physique")),
                formation(15.0, true, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides(),
                new BigDecimal("14.20"),
                Optional.of(profil(true, "14.20")));

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_MOYENNE_SOUS_SEUIL);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.BLOQUANT);
        assertThat(point.message()).isEqualTo("Moyenne inférieure au seuil de 15,00/20.");
    }

    @Test
    void matiere_cle_non_mise_en_avant_est_une_attention_avec_le_libelle() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Chimie")),
                formation(13.0, true, "Mathématiques", "Chimie"),
                QuestionnaireTestData.reponsesValides());

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_MATIERE_CLE_NON_MISE_EN_AVANT);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.ATTENTION);
        assertThat(point.message()).isEqualTo("Matière clé non mise en avant : Chimie.");
    }

    @Test
    void budget_depasse_est_une_attention_avec_les_montants_reels() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .budget(BudgetCode.MOINS_30K)
                .construire();

        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                reponses);

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_BUDGET_DEPASSE);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.ATTENTION);
        assertThat(point.message())
                .isEqualTo("Frais annuels de 45 000 DH supérieurs à ton budget maximal de 30 000 DH.");
    }

    @Test
    void ville_non_souhaitee_est_une_attention_avec_le_nom_de_la_ville() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .villes(VilleCode.RABAT)
                .construire();

        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                reponses);

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_VILLE_NON_SOUHAITEE);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.ATTENTION);
        assertThat(point.message()).isEqualTo("École située à Casablanca, hors de tes villes acceptées.");
    }

    @Test
    void type_ecole_different_est_une_information_avec_les_deux_statuts() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .typeEcole(TypeEcoleCode.PUBLIC)
                .construire();

        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                reponses);

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_TYPE_ECOLE_DIFFERENT);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).isEqualTo("École privée alors que tu vises le public.");
    }

    @Test
    void domaine_a_eviter_sans_match_est_une_attention() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .domainesPreferes(DomaineCode.IA)
                .domainesEviter(DomaineCode.DEV)
                .construire();

        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                reponses);

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_DOMAINE_A_EVITER);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.ATTENTION);
        assertThat(point.message()).isEqualTo("Filière dans un domaine que tu voulais éviter : Développement.");
    }

    @Test
    void domaine_a_eviter_en_conflit_avec_un_prefere_reste_une_information() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .domainesPreferes(DomaineCode.DEV)
                .domainesEviter(DomaineCode.DEV)
                .construire();

        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                reponses);

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_DOMAINE_A_EVITER);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).contains("Développement").contains("à la fois");
    }

    @Test
    void admission_sur_concours_est_une_information() {
        EcoleDto ecoleConcours = ecole("Casablanca", StatutEcoleCode.PRIVE, "Concours", 45_000);
        FiliereReferenceDto filiere = filiere(ecoleConcours, List.of(DomaineCode.DEV),
                formation(13.0, true, "Mathématiques", "Physique"));

        List<PointAttention> points = evaluer(
                filiere,
                formation(13.0, true, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides());

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_ADMISSION_SUR_CONCOURS);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).isEqualTo("Admission sur concours.");
    }

    @Test
    void alternance_souhaitee_mais_absente_est_une_information() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, false, "Mathématiques", "Physique")),
                formation(13.0, false, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides());

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_ALTERNANCE_NON_DISPONIBLE);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).isEqualTo("Pas d'alternance proposée.");
    }

    @Test
    void profil_academique_incomplet_est_une_information() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides(),
                MOYENNE_PROFIL,
                Optional.of(profil(false, "16.00")));

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_PROFIL_ACADEMIQUE_INCOMPLET);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).isEqualTo("Score basé sur ta moyenne déclarée.");
    }

    @Test
    void profil_indisponible_est_une_information() {
        List<PointAttention> points = evaluer(
                filiereBase(formation(13.0, true, "Mathématiques", "Physique")),
                formation(13.0, true, "Mathématiques", "Physique"),
                QuestionnaireTestData.reponsesValides(),
                MOYENNE_PROFIL,
                Optional.empty());

        PointAttention point = unique(points);
        assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_PROFIL_INDISPONIBLE);
        assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.INFO);
        assertThat(point.message()).isEqualTo("Profil momentanément indisponible.");
    }

    // --- Ordre, déduplication et intégration --------------------------------

    @Test
    void les_points_sont_tries_par_gravite_stable_bloquant_puis_attention_puis_info() {
        EcoleDto ecoleConcours = ecole("Casablanca", StatutEcoleCode.PRIVE, "Concours", 45_000);
        FormationDto formation = formation(15.0, false, "Chimie");
        FiliereReferenceDto filiere = filiere(ecoleConcours, List.of(DomaineCode.DEV), formation);
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .budget(BudgetCode.MOINS_30K)
                .villes(VilleCode.RABAT)
                .construire();

        List<PointAttention> points = evaluer(filiere, formation, reponses,
                new BigDecimal("14.20"), Optional.of(profil(true, "14.20")));

        assertThat(points).extracting(PointAttention::gravite)
                .containsExactly(
                        PointAttention.Gravite.BLOQUANT,
                        PointAttention.Gravite.ATTENTION,
                        PointAttention.Gravite.ATTENTION,
                        PointAttention.Gravite.ATTENTION,
                        PointAttention.Gravite.INFO,
                        PointAttention.Gravite.INFO);
        assertThat(points).extracting(PointAttention::code)
                .containsExactly(
                        PointsAttentionEvaluator.CODE_MOYENNE_SOUS_SEUIL,
                        PointsAttentionEvaluator.CODE_MATIERE_CLE_NON_MISE_EN_AVANT,
                        PointsAttentionEvaluator.CODE_VILLE_NON_SOUHAITEE,
                        PointsAttentionEvaluator.CODE_BUDGET_DEPASSE,
                        PointsAttentionEvaluator.CODE_ADMISSION_SUR_CONCOURS,
                        PointsAttentionEvaluator.CODE_ALTERNANCE_NON_DISPONIBLE);
    }

    @Test
    void aucun_point_d_attention_n_est_en_double_pour_une_meme_cause() {
        FormationDto formation = formation(13.0, true, "Chimie", "Chimie", " chimie ");
        FiliereReferenceDto filiere = filiereBase(formation);
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .domainesPreferes(DomaineCode.IA)
                .domainesEviter(DomaineCode.DEV, DomaineCode.DEV)
                .construire();

        List<PointAttention> points = evaluer(filiere, formation, reponses);

        assertThat(points.stream()
                .filter(p -> p.code().equals(PointsAttentionEvaluator.CODE_MATIERE_CLE_NON_MISE_EN_AVANT))
                .count()).isEqualTo(1);
        assertThat(points.stream()
                .filter(p -> p.code().equals(PointsAttentionEvaluator.CODE_DOMAINE_A_EVITER))
                .count()).isEqualTo(1);
        assertThat(points).hasSize(2);
    }
}
