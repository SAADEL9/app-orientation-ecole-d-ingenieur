package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.CategorieMatiereCode;
import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.MatiereForteDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.dto.MatiereCode;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SousScoreAcademiqueTest {

    private static CritereDto critere(Double seuil, String... cles) {
        return new CritereDto(seuil, cles == null ? null : List.of(cles));
    }

    private static ResumeAcademiqueDto resume(MatiereForteDto... matieres) {
        return new ResumeAcademiqueDto(null, null, null, null, null, Arrays.asList(matieres));
    }

    private static MatiereForteDto matiere(String code, String libelle, CategorieMatiereCode categorie, String note) {
        return new MatiereForteDto(code, libelle, categorie, new BigDecimal(note));
    }

    @Nested
    class Seuil {

        @Test
        void sans_critere_ni_seuil_le_score_est_neutre_et_admissible() {
            SousScoreAcademique.Resultat sansCritere = SousScoreAcademique.calculer(
                    new BigDecimal("11.00"), null, Set.of());
            SousScoreAcademique.Resultat sansSeuil = SousScoreAcademique.calculer(
                    new BigDecimal("11.00"), critere(null), Set.of());

            assertThat(sansCritere.score()).isEqualTo(60);
            assertThat(sansCritere.admissible()).isTrue();
            assertThat(sansCritere.explication()).contains("neutre");
            assertThat(sansSeuil.score()).isEqualTo(60);
            assertThat(sansSeuil.admissible()).isTrue();
            assertThat(sansSeuil.explication()).isEqualTo(sansCritere.explication());
        }

        @Test
        void moyenne_egale_au_seuil_est_admissible_et_vaut_78_sans_matiere_cle() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), critere(14.0), Set.of());

            // base = 70 + 30 * 0 = 70 ; 0,75 * 70 + 0,25 * 100 = 77,5 -> 78
            assertThat(resultat.admissible()).isTrue();
            assertThat(resultat.score()).isEqualTo(78);
            assertThat(resultat.explication())
                    .contains("Ta moyenne de 14,00 atteint tout juste le seuil de 14,00");
        }

        @Test
        void moyenne_au_dessus_du_seuil_progresse_lineairement() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("16.00"), critere(14.0), Set.of());

            // base = 70 + 30 * (2 / 6) = 80 ; 0,75 * 80 + 25 = 85
            assertThat(resultat.admissible()).isTrue();
            assertThat(resultat.score()).isEqualTo(85);
            assertThat(resultat.explication())
                    .contains("Ta moyenne de 16,00 dépasse le seuil de 14,00");
        }

        @Test
        void la_progression_est_plafonnee_a_un_quand_la_moyenne_atteint_20() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("20.00"), critere(14.0), Set.of());

            // base = 70 + 30 * min(1, 6 / 6) = 100 ; 0,75 * 100 + 25 = 100
            assertThat(resultat.admissible()).isTrue();
            assertThat(resultat.score()).isEqualTo(100);
        }

        @Test
        void un_seuil_proche_de_20_utilise_le_plancher_de_denominateur() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("20.00"), critere(19.9), Set.of());

            // 20 - 19,9 = 0,1 au-dessus du plancher 0,01 : progression 1, base 100
            assertThat(resultat.score()).isEqualTo(100);
        }

        @Test
        void un_seuil_de_20_ne_divise_jamais_par_zero() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("20.00"), critere(20.0), Set.of());

            // progression 0 / 0,01 = 0, base 70 ; 0,75 * 70 + 25 = 77,5 -> 78
            assertThat(resultat.admissible()).isTrue();
            assertThat(resultat.score()).isEqualTo(78);
        }

        @Test
        void moyenne_sous_le_seuil_est_non_admissible_avec_base_proportionnelle() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("10.00"), critere(14.0), Set.of());

            // base = 70 * 10 / 14 = 50 ; 0,75 * 50 + 25 = 62,5 -> 63
            assertThat(resultat.admissible()).isFalse();
            assertThat(resultat.score()).isEqualTo(63);
            assertThat(resultat.explication())
                    .contains("Ta moyenne de 10,00 est inférieure au seuil de 14,00");
        }

        @Test
        void une_moyenne_nulle_sous_le_seuil_donne_le_minimum_de_couverture() {
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    BigDecimal.ZERO, critere(14.0), Set.of());

            // base = 0 ; couverture 1 -> 25
            assertThat(resultat.score()).isEqualTo(25);
            assertThat(resultat.admissible()).isFalse();
        }
    }

    @Nested
    class Couverture {

        @Test
        void couverture_partielle_entre_matieres_declarees_et_matieres_cles() {
            Set<String> fortes = SousScoreAcademique.famillesFortes(List.of(MatiereCode.MATHS), Optional.empty());
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), critere(14.0, "Mathématiques", "Physique"), fortes);

            // base 70 ; couverture 1/2 -> 0,75 * 70 + 25 * 0,5 = 65
            assertThat(resultat.score()).isEqualTo(65);
            assertThat(resultat.explication()).contains("Matières clés couvertes : 1/2");
        }

        @Test
        void le_releve_couvre_physique_et_chimie_graces_au_code_pc() {
            ResumeAcademiqueDto avecPc = resume(matiere("PC", "Physique-Chimie", CategorieMatiereCode.PHYSIQUE_CHIMIE, "14"));
            ResumeAcademiqueDto noteFaible = resume(matiere("PC", "Physique-Chimie", CategorieMatiereCode.PHYSIQUE_CHIMIE, "11.5"));
            CritereDto critere = critere(14.0, "Physique", "Chimie");

            SousScoreAcademique.Resultat avec = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), critere,
                    SousScoreAcademique.famillesFortes(List.of(MatiereCode.SVT), Optional.of(avecPc)));
            SousScoreAcademique.Resultat sans = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), critere,
                    SousScoreAcademique.famillesFortes(List.of(MatiereCode.SVT), Optional.of(noteFaible)));

            // couverture 2/2 = 1 -> 77,5 -> 78 ; couverture 0/2 = 0 -> 52,5 -> 53
            assertThat(avec.score()).isEqualTo(78);
            assertThat(avec.explication()).contains("Toutes les matières clés sont couvertes (2/2)");
            assertThat(sans.score()).isEqualTo(53);
        }

        @Test
        void les_matieres_du_releve_et_les_matieres_declarees_sont_unies() {
            ResumeAcademiqueDto releve = resume(
                    matiere("MATH", "Mathématiques", CategorieMatiereCode.MATHEMATIQUES, "15"),
                    matiere("SVT", "Sciences de la Vie et de la Terre", CategorieMatiereCode.SVT, "13"));
            Set<String> fortes = SousScoreAcademique.famillesFortes(
                    List.of(MatiereCode.PHYSIQUE), Optional.of(releve));

            assertThat(fortes).containsExactlyInAnyOrder("physique", "mathematiques", "svt");
        }

        @Test
        void une_note_de_12_est_prise_en_compte_mais_11_99_est_ignoree() {
            ResumeAcademiqueDto pile = resume(
                    matiere("MATH", "Mathématiques", CategorieMatiereCode.MATHEMATIQUES, "12"),
                    matiere("SI", "Sciences de l'ingénieur", CategorieMatiereCode.SCIENCES_INGENIEUR, "11.99"));

            Set<String> fortes = SousScoreAcademique.famillesFortes(List.of(), Optional.of(pile));

            assertThat(fortes).containsExactly("mathematiques");
        }

        @Test
        void des_cles_vides_donnent_une_couverture_totale() {
            SousScoreAcademique.Resultat sansCle = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), critere(14.0), Set.of());
            SousScoreAcademique.Resultat listeNulle = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"), new CritereDto(14.0, null), Set.of());

            assertThat(sansCle.explication()).contains("Aucune matière clé");
            assertThat(listeNulle.score()).isEqualTo(sansCle.score());
        }

        @Test
        void les_cles_en_doublon_ou_vides_ne_faussent_pas_le_denominateur() {
            Set<String> fortes = SousScoreAcademique.famillesFortes(List.of(MatiereCode.MATHS), Optional.empty());
            SousScoreAcademique.Resultat resultat = SousScoreAcademique.calculer(
                    new BigDecimal("14.00"),
                    new CritereDto(14.0, Arrays.asList("Mathématiques", "mathématiques", " ", "", null)),
                    fortes);

            assertThat(resultat.explication()).contains("Toutes les matières clés sont couvertes (1/1)");
            assertThat(resultat.score()).isEqualTo(78);
        }
    }

    @Nested
    class FamillesFortes {

        @Test
        void toutes_les_matieres_declarees_sont_mappees() {
            for (MatiereCode matiere : MatiereCode.values()) {
                Set<String> familles = SousScoreAcademique.famillesFortes(List.of(matiere), Optional.empty());
                assertThat(familles).as("matière %s", matiere).isNotEmpty();
            }
            assertThat(SousScoreAcademique.famillesFortes(
                    List.of(MatiereCode.MATHS, MatiereCode.PHYSIQUE, MatiereCode.CHIMIE,
                            MatiereCode.SVT, MatiereCode.INFORMATIQUE, MatiereCode.SCIENCES_INGENIEUR,
                            MatiereCode.LANGUES), Optional.empty()))
                    .containsExactlyInAnyOrder("mathematiques", "physique", "chimie", "svt",
                            "informatique", "sciences_ingenieur", "langues");
        }

        @Test
        void les_codes_du_releve_sont_mappes_vers_les_familles() {
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(resume(
                    matiere("MATH", "Maths", CategorieMatiereCode.MATHEMATIQUES, "16")))))
                    .containsExactly("mathematiques");
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(resume(
                    matiere("SI", "Sciences de l'ingénieur", CategorieMatiereCode.SCIENCES_INGENIEUR, "16")))))
                    .containsExactly("sciences_ingenieur");
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(resume(
                    matiere("ANG", "Anglais", CategorieMatiereCode.LANGUES, "16")))))
                    .containsExactly("langues");
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(resume(
                    matiere("INFO", "Informatique", CategorieMatiereCode.INFORMATIQUE, "16")))))
                    .containsExactly("informatique");
        }

        @Test
        void un_code_inconnu_retombe_sur_le_texte_et_la_categorie() {
            Set<String> familles = SousScoreAcademique.famillesFortes(List.of(), Optional.of(resume(
                    matiere("XX", "Sciences de la vie", CategorieMatiereCode.SVT, "15"))));

            assertThat(familles).containsExactly("svt");
        }

        @Test
        void les_libelles_francais_sont_reconnus_par_les_familles() {
            assertThat(SousScoreAcademique.famillesDepuisTexte("Sciences de la vie")).containsExactly("svt");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Sciences de l'ingénieur"))
                    .containsExactly("sciences_ingenieur");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Technologie"))
                    .containsExactly("sciences_ingenieur");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Anglais")).containsExactly("langues");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Physique-Chimie"))
                    .containsExactlyInAnyOrder("physique", "chimie");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Mathématiques")).containsExactly("mathematiques");
            assertThat(SousScoreAcademique.famillesDepuisTexte("Informatique")).containsExactly("informatique");
        }

        @Test
        void un_texte_inconnu_est_conserve_normalise_pour_une_correspondance_exacte() {
            assertThat(SousScoreAcademique.famillesDepuisTexte("  Éducation Islamique "))
                    .containsExactly("education islamique");
            assertThat(SousScoreAcademique.famillesDepuisTexte("   ")).isEmpty();
            assertThat(SousScoreAcademique.famillesDepuisTexte(null)).isEmpty();
        }

        @Test
        void les_entrees_nulles_ou_vides_sont_ignorees() {
            assertThat(SousScoreAcademique.famillesFortes(null, null)).isEmpty();
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.empty())).isEmpty();

            ResumeAcademiqueDto resumeAvecNuls = new ResumeAcademiqueDto(null, null, null, null, null, null);
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(resumeAvecNuls))).isEmpty();

            ResumeAcademiqueDto avecNoteNulle = resume(
                    new MatiereForteDto("MATH", "Mathématiques", CategorieMatiereCode.MATHEMATIQUES, null),
                    null);
            assertThat(SousScoreAcademique.famillesFortes(List.of(), Optional.of(avecNoteNulle))).isEmpty();
        }
    }
}
