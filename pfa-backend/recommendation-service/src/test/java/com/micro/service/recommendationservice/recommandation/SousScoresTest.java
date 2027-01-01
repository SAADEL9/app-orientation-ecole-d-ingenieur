package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.AlternanceCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.MetierCode;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;
import com.micro.service.recommendationservice.support.ReponsesTestBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class SousScoresTest {

    private static EcoleDto ecole(String ville, StatutEcoleCode statut, Integer frais) {
        return new EcoleDto(1L, "École test", statut, ville, "Dossier", frais);
    }

    private static FormationDto formation(Long id, Boolean alternance) {
        return new FormationDto(id, "Formation " + id, "Cycle ingénieur", 5, null, null, alternance);
    }

    @Nested
    class Domaine {

        @Test
        void match_au_rang_1_vaut_100() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart().domainesPreferes(DomaineCode.DEV, DomaineCode.DATA).construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("Développement").contains("préférence n°1");
            assertThat(resultat.pointAttention()).isNull();
        }

        @Test
        void match_au_rang_2_vaut_75() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart().domainesPreferes(DomaineCode.DATA, DomaineCode.DEV).construire());

            assertThat(resultat.score()).isEqualTo(75);
            assertThat(resultat.explication()).contains("préférence n°2");
        }

        @Test
        void match_au_rang_3_vaut_50() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DATA, DomaineCode.IA, DomaineCode.DEV).construire());

            assertThat(resultat.score()).isEqualTo(50);
            assertThat(resultat.explication()).contains("préférence n°3");
        }

        @Test
        void le_meilleur_rang_parmi_plusieurs_domaines_est_retenu() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.CYBER, DomaineCode.DATA, DomaineCode.DEV),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DEV, DomaineCode.DATA, DomaineCode.CYBER).construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("Développement").contains("n°1");
        }

        @Test
        void aucun_match_donne_le_score_neutre_de_20() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.CYBER),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DEV)
                            .domainesEviter()
                            .construire());

            assertThat(resultat.score()).isEqualTo(20);
            assertThat(resultat.explication()).contains("Aucun domaine");
            assertThat(resultat.pointAttention()).isNull();
        }

        @Test
        void un_domaine_evite_sans_match_prefere_vaut_0_et_declenche_une_attention() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.GENIE_CIVIL),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DEV)
                            .domainesEviter(DomaineCode.GENIE_CIVIL)
                            .construire());

            assertThat(resultat.score()).isZero();
            assertThat(resultat.explication()).contains("Génie civil");
            assertThat(resultat.pointAttention()).isNotNull();
            assertThat(resultat.pointAttention().code()).isEqualTo(SousScoreDomaine.CODE_DOMAINE_A_EVITER);
            assertThat(resultat.pointAttention().gravite()).isEqualTo(PointAttention.Gravite.ATTENTION);
            assertThat(resultat.pointAttention().message()).contains("Génie civil");
        }

        @Test
        void un_domaine_a_la_fois_prefere_et_evite_garde_le_match_avec_un_point_info() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DEV)
                            .domainesEviter(DomaineCode.DEV)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("figure aussi dans les domaines que tu souhaites éviter");
            assertThat(resultat.pointAttention()).isNotNull();
            assertThat(resultat.pointAttention().code()).isEqualTo(SousScoreDomaine.CODE_DOMAINE_A_EVITER);
            assertThat(resultat.pointAttention().gravite()).isEqualTo(PointAttention.Gravite.INFO);
            assertThat(resultat.pointAttention().message()).contains("Développement");
        }

        @Test
        void un_autre_domaine_evite_present_sur_la_filiere_ajoute_aussi_un_point_info() {
            SousScoreDomaine.Resultat resultat = SousScoreDomaine.calculer(
                    List.of(DomaineCode.DEV, DomaineCode.DATA),
                    ReponsesTestBuilder.depart()
                            .domainesPreferes(DomaineCode.DEV)
                            .domainesEviter(DomaineCode.DATA)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("bien que la filière comporte aussi")
                    .contains("Data");
            assertThat(resultat.pointAttention()).isNotNull();
            assertThat(resultat.pointAttention().gravite()).isEqualTo(PointAttention.Gravite.INFO);
            assertThat(resultat.pointAttention().message()).contains("Data");
        }

        @Test
        void une_filiere_sans_domaine_ou_liste_nulle_reste_neutre() {
            assertThat(SousScoreDomaine.calculer(null, ReponsesTestBuilder.depart().construire()).score())
                    .isEqualTo(20);
            assertThat(SousScoreDomaine.calculer(List.of(), ReponsesTestBuilder.depart().construire()).score())
                    .isEqualTo(20);
            assertThat(SousScoreDomaine.calculer(
                    Arrays.asList((DomaineCode) null), ReponsesTestBuilder.depart().construire()).score())
                    .isEqualTo(20);
        }
    }

    @Nested
    class Contraintes {

        @Test
        void partout_accepte_toutes_les_villes() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(BudgetCode.PLUS_90K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("toutes les villes (école à Casablanca)");
        }

        @Test
        void une_ville_acceptee_est_reconnue_sans_tenir_compte_de_la_casse() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.CASABLANCA)
                            .budget(BudgetCode.PLUS_90K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("ville que tu acceptes");
        }

        @Test
        void une_ville_refusee_annule_la_part_ville() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.RABAT)
                            .budget(BudgetCode.PLUS_90K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            // 0,4 * 0 + 0,4 * 100 + 0,2 * 100 = 60
            assertThat(resultat.score()).isEqualTo(60);
            assertThat(resultat.explication()).contains("hors de tes villes acceptées");
        }

        @Test
        void une_ecole_sans_ville_ni_statut_ni_frais_ne_provoque_pas_d_erreur() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole(null, null, null),
                    ReponsesTestBuilder.depart().budget(null).typeEcole(null).construire());

            // ville 0, budget non applicable 100, type non précisé 100
            assertThat(resultat.score()).isEqualTo(60);
            assertThat(resultat.explication()).contains("non renseignée")
                    .contains("Aucun budget maximal")
                    .contains("Type d'école non précisé");
        }

        @Test
        void ecole_nulle_reste_une_contrainte_neutre_sans_exception() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    null, ReponsesTestBuilder.depart().budget(null).typeEcole(null).construire());

            assertThat(resultat.score()).isBetween(0, 100);
            assertThat(resultat.explication()).isNotBlank();
        }

        @Test
        void budget_respecte_vaut_100() {
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 25000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(BudgetCode.MOINS_30K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("25 000 DH").contains("budget maximal de 30 000 DH");
        }

        @Test
        void budget_depasse_decroit_lineairement_puis_tombe_a_zero() {
            // 45 000 pour 30 000 : budget = 100 * (1 - 15 000 / 30 000) = 50
            // score = 0,4 * 100 + 0,4 * 50 + 0,2 * 100 = 80
            SousScoreContraintes.Resultat partiel = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(BudgetCode.MOINS_30K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());
            // 60 000 pour 30 000 : budget = 0 -> score 60
            SousScoreContraintes.Resultat nul = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 60000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(BudgetCode.MOINS_30K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            assertThat(partiel.score()).isEqualTo(80);
            assertThat(partiel.explication())
                    .contains("Frais annuels de 45 000 DH supérieurs à ton budget maximal de 30 000 DH");
            assertThat(nul.score()).isEqualTo(60);
        }

        @Test
        void les_quatre_plafonds_sont_appliques() {
            ReponsesTestBuilder base = ReponsesTestBuilder.depart()
                    .villes(VilleCode.PARTOUT)
                    .typeEcole(TypeEcoleCode.LES_DEUX);

            assertThat(SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 60000),
                    base.budget(BudgetCode.DE_30K_A_60K).construire()).score()).isEqualTo(100);
            assertThat(SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 90000),
                    base.budget(BudgetCode.DE_60K_A_90K).construire()).score()).isEqualTo(100);
            assertThat(SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 180000),
                    base.budget(BudgetCode.DE_60K_A_90K).construire()).score()).isEqualTo(60);
            assertThat(SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 500000),
                    base.budget(BudgetCode.PLUS_90K).construire()).score()).isEqualTo(100);
        }

        @Test
        void budget_absent_ou_frais_inconnus_sont_neutres() {
            SousScoreContraintes.Resultat sansBudget = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(null)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());
            SousScoreContraintes.Resultat sansFrais = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, null),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.PARTOUT)
                            .budget(BudgetCode.MOINS_30K)
                            .typeEcole(TypeEcoleCode.LES_DEUX)
                            .construire());

            assertThat(sansBudget.score()).isEqualTo(100);
            assertThat(sansBudget.explication()).contains("Aucun budget maximal");
            assertThat(sansFrais.score()).isEqualTo(100);
            assertThat(sansFrais.explication()).contains("Frais scolaires non renseignés");
        }

        @Test
        void type_d_ecole_correspondant_ou_les_deux_vaut_100() {
            ReponsesTestBuilder base = ReponsesTestBuilder.depart()
                    .villes(VilleCode.PARTOUT)
                    .budget(BudgetCode.PLUS_90K);

            SousScoreContraintes.Resultat publicOk = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PUBLIC, 0),
                    base.typeEcole(TypeEcoleCode.PUBLIC).construire());
            SousScoreContraintes.Resultat priveOk = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    base.typeEcole(TypeEcoleCode.PRIVE).construire());
            SousScoreContraintes.Resultat lesDeux = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    base.typeEcole(TypeEcoleCode.LES_DEUX).construire());

            assertThat(publicOk.score()).isEqualTo(100);
            assertThat(publicOk.explication()).contains("Type d'école conforme : publique");
            assertThat(priveOk.score()).isEqualTo(100);
            assertThat(priveOk.explication()).contains("Type d'école conforme : privée");
            assertThat(lesDeux.score()).isEqualTo(100);
            assertThat(lesDeux.explication()).contains("aussi bien les écoles publiques que privées");
        }

        @Test
        void un_type_d_ecole_different_ne_vaut_que_30() {
            // 0,4 * 100 + 0,4 * 100 + 0,2 * 30 = 86
            ReponsesTestBuilder base = ReponsesTestBuilder.depart()
                    .villes(VilleCode.PARTOUT)
                    .budget(BudgetCode.PLUS_90K);

            SousScoreContraintes.Resultat publicSurPrive = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    base.typeEcole(TypeEcoleCode.PUBLIC).construire());
            SousScoreContraintes.Resultat priveSurPublic = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PUBLIC, 0),
                    base.typeEcole(TypeEcoleCode.PRIVE).construire());
            SousScoreContraintes.Resultat statutInconnu = SousScoreContraintes.calculer(
                    ecole("Casablanca", null, 0),
                    base.typeEcole(TypeEcoleCode.PUBLIC).construire());

            assertThat(publicSurPrive.score()).isEqualTo(86);
            assertThat(publicSurPrive.explication())
                    .contains("École privée alors que tu vises le public");
            assertThat(priveSurPublic.score()).isEqualTo(86);
            assertThat(priveSurPublic.explication())
                    .contains("École publique alors que tu vises le privé");
            assertThat(statutInconnu.score()).isEqualTo(86);
            assertThat(statutInconnu.explication()).contains("Statut de l'école non renseigné");
        }

        @Test
        void combinaison_ville_refusee_budget_depasse_et_type_different() {
            // ville 0, budget 50, type 30 -> 0,4 * 50 + 0,2 * 30 = 26
            SousScoreContraintes.Resultat resultat = SousScoreContraintes.calculer(
                    ecole("Casablanca", StatutEcoleCode.PRIVE, 45000),
                    ReponsesTestBuilder.depart()
                            .villes(VilleCode.RABAT)
                            .budget(BudgetCode.MOINS_30K)
                            .typeEcole(TypeEcoleCode.PUBLIC)
                            .construire());

            assertThat(resultat.score()).isEqualTo(26);
        }
    }

    @Nested
    class Objectifs {

        static Stream<Arguments> metiers_cibles() {
            return Stream.of(
                    Arguments.of(MetierCode.DEVELOPPEUR, DomaineCode.DEV),
                    Arguments.of(MetierCode.DATA_SCIENTIST, DomaineCode.DATA),
                    Arguments.of(MetierCode.DATA_SCIENTIST, DomaineCode.IA),
                    Arguments.of(MetierCode.CYBER, DomaineCode.CYBER),
                    Arguments.of(MetierCode.RESEAUX, DomaineCode.TELECOMS),
                    Arguments.of(MetierCode.CIVIL, DomaineCode.GENIE_CIVIL),
                    Arguments.of(MetierCode.MECANIQUE, DomaineCode.MECANIQUE),
                    Arguments.of(MetierCode.INDUSTRIEL, DomaineCode.INDUSTRIEL),
                    Arguments.of(MetierCode.ENERGIE, DomaineCode.ENERGIE)
            );
        }

        @ParameterizedTest
        @MethodSource("metiers_cibles")
        void chaque_metier_cible_ses_domaines_et_vaut_100(MetierCode metier, DomaineCode domaine) {
            SousScoreObjectifs.Resultat resultat = SousScoreObjectifs.calculer(
                    List.of(domaine),
                    ReponsesTestBuilder.depart().metierVise(metier).construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("correspond aux domaines de la filière");
        }

        @Test
        void metier_inconnu_ou_absent_vaut_le_score_neutre_de_60() {
            SousScoreObjectifs.Resultat inconnu = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart().metierVise(MetierCode.INCONNU).construire());
            SousScoreObjectifs.Resultat absent = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.DEV),
                    ReponsesTestBuilder.depart().metierVise(null).construire());

            assertThat(inconnu.score()).isEqualTo(60);
            assertThat(inconnu.explication()).contains("neutre");
            assertThat(absent.score()).isEqualTo(60);
            assertThat(absent.explication()).isEqualTo(inconnu.explication());
        }

        @Test
        void sans_correspondance_du_metier_la_preference_de_domaine_donne_60() {
            SousScoreObjectifs.Resultat resultat = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.DATA),
                    ReponsesTestBuilder.depart()
                            .metierVise(MetierCode.CYBER)
                            .domainesPreferes(DomaineCode.DATA)
                            .construire());

            assertThat(resultat.score()).isEqualTo(60);
            assertThat(resultat.explication()).contains("tes domaines préférés").contains("Data");
        }

        @Test
        void sans_correspondance_du_metier_ni_des_preferences_le_score_est_25() {
            SousScoreObjectifs.Resultat resultat = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.MECANIQUE),
                    ReponsesTestBuilder.depart()
                            .metierVise(MetierCode.CYBER)
                            .domainesPreferes(DomaineCode.DEV)
                            .construire());

            assertThat(resultat.score()).isEqualTo(25);
            assertThat(resultat.explication()).contains("Ni ton métier visé ni tes domaines préférés");
        }

        @Test
        void une_filiere_sans_domaine_connu_du_metier_vaut_25() {
            SousScoreObjectifs.Resultat vide = SousScoreObjectifs.calculer(
                    null, ReponsesTestBuilder.depart().metierVise(MetierCode.CYBER).construire());
            SousScoreObjectifs.Resultat autre = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.ENERGIE),
                    ReponsesTestBuilder.depart().metierVise(MetierCode.CYBER).domainesPreferes().construire());

            assertThat(vide.score()).isEqualTo(25);
            assertThat(autre.score()).isEqualTo(25);
        }

        @Test
        void la_correspondance_metier_est_recherchee_sur_tous_les_domaines_de_la_filiere() {
            SousScoreObjectifs.Resultat resultat = SousScoreObjectifs.calculer(
                    List.of(DomaineCode.CYBER, DomaineCode.IA),
                    ReponsesTestBuilder.depart()
                            .metierVise(MetierCode.DATA_SCIENTIST)
                            .domainesPreferes(DomaineCode.DEV)
                            .construire());

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("Intelligence artificielle");
        }
    }

    @Nested
    class Alternance {

        @Test
        void souhait_absent_vaut_le_score_neutre_de_60() {
            SousScoreAlternance.Resultat resultat = SousScoreAlternance.calculer(
                    null, List.of(formation(1L, true)));

            assertThat(resultat.score()).isEqualTo(60);
            assertThat(resultat.explication()).contains("non précisé");
        }

        @Test
        void oui_avec_alternance_proposee_vaut_100() {
            SousScoreAlternance.Resultat resultat = SousScoreAlternance.calculer(
                    AlternanceCode.OUI, List.of(formation(1L, false), formation(2L, true)));

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("proposée en alternance");
        }

        @Test
        void oui_sans_alternance_proposee_vaut_30() {
            SousScoreAlternance.Resultat resultat = SousScoreAlternance.calculer(
                    AlternanceCode.OUI, Arrays.asList(formation(1L, false), formation(2L, null), null));

            assertThat(resultat.score()).isEqualTo(30);
            assertThat(resultat.explication()).contains("Aucune formation");
        }

        @Test
        void oui_avec_liste_vide_ou_nulle_vaut_30() {
            assertThat(SousScoreAlternance.calculer(AlternanceCode.OUI, List.of()).score()).isEqualTo(30);
            assertThat(SousScoreAlternance.calculer(AlternanceCode.OUI, null).score()).isEqualTo(30);
        }

        @Test
        void non_sans_alternance_proposee_vaut_100() {
            SousScoreAlternance.Resultat resultat = SousScoreAlternance.calculer(
                    AlternanceCode.NON, List.of(formation(1L, false)));

            assertThat(resultat.score()).isEqualTo(100);
            assertThat(resultat.explication()).contains("conformément à ton souhait");
        }

        @Test
        void non_avec_alternance_proposee_vaut_70() {
            SousScoreAlternance.Resultat resultat = SousScoreAlternance.calculer(
                    AlternanceCode.NON, List.of(formation(1L, true)));

            assertThat(resultat.score()).isEqualTo(70);
            assertThat(resultat.explication()).contains("mais tu préfères une formation classique");
        }

        @Test
        void peu_importe_vaut_80_quelle_que_soit_l_offre() {
            assertThat(SousScoreAlternance.calculer(
                    AlternanceCode.PEU_IMPORTE, List.of(formation(1L, true))).score()).isEqualTo(80);
            assertThat(SousScoreAlternance.calculer(
                    AlternanceCode.PEU_IMPORTE, List.of()).score()).isEqualTo(80);
        }
    }
}
