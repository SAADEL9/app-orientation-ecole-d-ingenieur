package com.micro.service.recommendationservice.recommandation;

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
import com.micro.service.recommendationservice.dto.MatiereCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.support.QuestionnaireTestData;
import com.micro.service.recommendationservice.support.ReponsesTestBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MoteurRecommandationTest {

    private static final MoteurRecommandation MOTEUR = new MoteurRecommandation();

    // --- Fixtures -----------------------------------------------------------

    private static EcoleDto ecole(String ville, StatutEcoleCode statut, Integer frais) {
        return new EcoleDto(1L, "École test", statut, ville, "Dossier", frais);
    }

    private static EcoleDto ecoleCasablancaPrivee() {
        return ecole("Casablanca", StatutEcoleCode.PRIVE, 45000);
    }

    private static CritereDto critere(Double seuil, String... cles) {
        return new CritereDto(seuil, List.of(cles));
    }

    private static FormationDto formation(Long id, Double seuil, Boolean alternance, String... cles) {
        return new FormationDto(id, "Formation " + id, "Cycle ingénieur", 5, "Description",
                critere(seuil, cles), alternance);
    }

    private static FiliereReferenceDto filiere(
            Long id, String nom, EcoleDto ecole, List<DomaineCode> domaines, FormationDto... formations) {
        return new FiliereReferenceDto(id, nom, ecole, domaines, List.of(formations));
    }

    private static ProfilDto profil(boolean complet, String moyenne) {
        return new ProfilDto("Bachelier", "SM-A", 2025, "Bien", null, null, null,
                moyenne == null ? null : new BigDecimal(moyenne), "Casablanca", complet,
                Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static MatiereForteDto matiere(String code, String libelle, CategorieMatiereCode categorie, String note) {
        return new MatiereForteDto(code, libelle, categorie, new BigDecimal(note));
    }

    private static ResumeAcademiqueDto resume(MatiereForteDto... matieres) {
        return new ResumeAcademiqueDto(null, null, null, null, null, List.of(matieres));
    }

    private static ReponsesQuestionnaire reponses() {
        return QuestionnaireTestData.reponsesValides();
    }

    private static List<ScoreFiliere> calculer(ReponsesQuestionnaire reponses, List<FiliereReferenceDto> filieres) {
        return MOTEUR.calculer(reponses, Optional.empty(), Optional.empty(), filieres, Ponderation.DEFAUTS);
    }

    private static ScoreFiliere ligne(List<ScoreFiliere> resultats, long filiereId) {
        return resultats.stream()
                .filter(score -> Long.valueOf(filiereId).equals(score.filiereId()))
                .findFirst()
                .orElseThrow();
    }

    private static CritereScore critere(List<CritereScore> criteres, String cle) {
        return criteres.stream()
                .filter(c -> c.cle().equals(cle))
                .findFirst()
                .orElseThrow();
    }

    private static int scoreAttendu(List<CritereScore> criteres) {
        BigDecimal total = BigDecimal.ZERO;
        for (CritereScore critere : criteres) {
            total = total.add(critere.poidsEffectif().multiply(BigDecimal.valueOf(critere.sousScore())));
        }
        return Math.max(0, Math.min(100,
                total.movePointLeft(2).setScale(0, RoundingMode.HALF_UP).intValue()));
    }

    private static int contributionAttendue(CritereScore critere) {
        return critere.poidsEffectif().multiply(BigDecimal.valueOf(critere.sousScore()))
                .movePointLeft(2).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    private static Ponderation poids(int academique, int domaine, int contraintes, int objectifs, int alternance) {
        return new Ponderation(academique, domaine, contraintes, objectifs, alternance);
    }

    // --- Une ligne par filière ---------------------------------------------

    @Test
    void une_filiere_produit_une_seule_ligne_celle_de_la_formation_qui_maximise_le_score() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 15.0, false),
                formation(2L, 13.0, false));

        List<ScoreFiliere> resultats = calculer(reponses(), List.of(filiere));

        assertThat(resultats).hasSize(1);
        ScoreFiliere ligne = resultats.get(0);
        assertThat(ligne.rang()).isEqualTo(1);
        assertThat(ligne.filiereId()).isEqualTo(1L);
        assertThat(ligne.filiereNom()).isEqualTo("Génie informatique");
        assertThat(ligne.formation()).isNotNull();
        assertThat(ligne.formation().id()).isEqualTo(2L);
        assertThat(ligne.sousScoreAcademique()).isEqualTo(81);
        // (30*81 + 25*100 + 20*100 + 15*100 + 10*30) / 100 = 87,3 -> 87
        assertThat(ligne.score()).isEqualTo(87);
        assertThat(ligne.admissible()).isTrue();
    }

    @Test
    void avec_un_poids_academique_nul_le_departage_choisit_toujours_la_meilleure_formation() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 15.0, false),
                formation(2L, 13.0, false));

        List<ScoreFiliere> resultats = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), poids(0, 100, 0, 0, 0));

        // Les deux formations ont le même score (100) : on retient celle au
        // sous-score académique le plus élevé, puis admissible.
        assertThat(resultats).hasSize(1);
        assertThat(resultats.get(0).formation().id()).isEqualTo(2L);
        assertThat(resultats.get(0).score()).isEqualTo(100);
    }

    @Test
    void une_filiere_sans_formation_reste_presente_avec_un_score_academique_neutre() {
        FiliereReferenceDto sansFormation = filiere(9L, "Filière vide", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV));
        FiliereReferenceDto avecNul = new FiliereReferenceDto(10L, "Formation nulle", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), Arrays.asList((FormationDto) null));

        List<ScoreFiliere> resultats = new ArrayList<>(calculer(reponses(), List.of(sansFormation, avecNul)));
        resultats.sort((a, b) -> Long.compare(a.filiereId(), b.filiereId()));

        for (ScoreFiliere ligne : resultats) {
            assertThat(ligne.formation()).isNull();
            assertThat(ligne.admissible()).isFalse();
            assertThat(ligne.sousScoreAcademique()).isEqualTo(60);
            // (30*60 + 25*100 + 20*100 + 15*100 + 10*30) / 100 = 81
            assertThat(ligne.score()).isEqualTo(81);
            assertThat(critere(ligne.criteres(), "academique").explication())
                    .contains("Aucune formation n'est proposée");
        }
    }

    @Test
    void une_ecole_ou_des_domaines_absents_ne_font_pas_echouer_le_moteur() {
        FiliereReferenceDto incomplete = new FiliereReferenceDto(5L, "Filière minimale", null, null,
                List.of(formation(50L, null, null)));

        List<ScoreFiliere> resultats = calculer(reponses(), List.of(incomplete));

        assertThat(resultats).hasSize(1);
        ScoreFiliere ligne = resultats.get(0);
        assertThat(ligne.filiereId()).isEqualTo(5L);
        // neutre académique 60, domaine 20, contraintes: ville 0 + type 0 (prive vs
        // statut null) ... sans école : ville 0, budget frais inconnus 100, type 30
        assertThat(ligne.sousScoreAcademique()).isEqualTo(60);
        assertThat(critere(ligne.criteres(), "domaine").sousScore()).isEqualTo(20);
        assertThat(ligne.score()).isBetween(0, 100);
    }

    @Test
    void une_filiere_sous_le_seuil_reste_presente_avec_moyenne_sous_seuil_bloquant() {
        FiliereReferenceDto sousSeuil = filiere(1L, "Sous seuil", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 16.0, false, "Mathématiques", "Physique"));

        List<ScoreFiliere> resultats = MOTEUR.calculer(reponses(),
                Optional.of(profil(true, "14.20")), Optional.empty(),
                List.of(sousSeuil), Ponderation.DEFAUTS);

        assertThat(resultats).hasSize(1);
        ScoreFiliere ligne = resultats.get(0);
        assertThat(ligne.admissible()).isFalse();
        assertThat(ligne.rang()).isEqualTo(1);
        assertThat(ligne.pointsAttention()).anySatisfy(point -> {
            assertThat(point.code()).isEqualTo(PointsAttentionEvaluator.CODE_MOYENNE_SOUS_SEUIL);
            assertThat(point.gravite()).isEqualTo(PointAttention.Gravite.BLOQUANT);
        });
    }

    // --- Classement ---------------------------------------------------------

    @Test
    void les_admissibles_passent_avant_les_non_admissibles_meme_mieux_scorees() {
        FiliereReferenceDto admissible = filiere(1L, "Admissible", ecoleCasablancaPrivee(),
                List.of(DomaineCode.CYBER),
                formation(1L, 10.0, false));
        FiliereReferenceDto nonAdmissible = filiere(2L, "Non admissible", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(2L, 19.0, false));

        List<ScoreFiliere> resultats = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(nonAdmissible, admissible), poids(0, 100, 0, 0, 0));

        assertThat(resultats).extracting(ScoreFiliere::filiereId).containsExactly(1L, 2L);
        assertThat(resultats.get(0).admissible()).isTrue();
        assertThat(resultats.get(0).score()).isEqualTo(20);
        assertThat(resultats.get(0).rang()).isEqualTo(1);
        assertThat(resultats.get(1).admissible()).isFalse();
        assertThat(resultats.get(1).score()).isEqualTo(100);
        assertThat(resultats.get(1).rang()).isEqualTo(2);
    }

    @Test
    void a_admissibilite_egale_le_score_decroissant_determine_le_rang() {
        FiliereReferenceDto forte = filiere(1L, "Alpha", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 13.0, false));
        FiliereReferenceDto faible = filiere(2L, "Zeta", ecoleCasablancaPrivee(),
                List.of(DomaineCode.CYBER), formation(2L, 13.0, false));

        List<ScoreFiliere> resultats = calculer(reponses(), List.of(faible, forte));

        assertThat(resultats).extracting(ScoreFiliere::filiereId).containsExactly(1L, 2L);
        assertThat(resultats.get(0).score()).isGreaterThan(resultats.get(1).score());
    }

    @Test
    void a_score_egal_le_sous_score_academique_decide_avant_le_nom() {
        // Poids 1 / 99 : les scores arrondis sont tous deux 100, seul l'académique diffère.
        Ponderation poids = poids(1, 99, 0, 0, 0);
        FiliereReferenceDto meilleurAcademique = filiere(1L, "Zeta", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 10.0, false)); // académique 87
        FiliereReferenceDto moinsBonAcademique = filiere(2L, "Alpha", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(2L, 14.0, false)); // académique 78

        List<ScoreFiliere> resultats = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(meilleurAcademique, moinsBonAcademique), poids);

        assertThat(ligne(resultats, 1L).sousScoreAcademique()).isEqualTo(87);
        assertThat(ligne(resultats, 2L).sousScoreAcademique()).isEqualTo(78);
        assertThat(ligne(resultats, 1L).score()).isEqualTo(100);
        assertThat(ligne(resultats, 2L).score()).isEqualTo(100);
        assertThat(resultats).extracting(ScoreFiliere::filiereId).containsExactly(1L, 2L);
    }

    @Test
    void a_score_et_academique_egaux_le_nom_puis_l_identifiant_tranchent() {
        FiliereReferenceDto beta = filiere(3L, "Beta", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(30L, 13.0, false));
        FiliereReferenceDto alphaMajuscule = filiere(2L, "Alpha", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(20L, 13.0, false));
        FiliereReferenceDto alphaMinuscule = filiere(1L, "alpha", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(10L, 13.0, false));

        List<ScoreFiliere> resultats = calculer(reponses(), List.of(beta, alphaMajuscule, alphaMinuscule));

        assertThat(resultats).extracting(ScoreFiliere::filiereId).containsExactly(1L, 2L, 3L);
        assertThat(resultats).extracting(ScoreFiliere::rang).containsExactly(1, 2, 3);
    }

    @Test
    void le_determinisme_est_total_quel_que_l_ordre_d_entree() {
        List<FiliereReferenceDto> filieres = List.of(
                filiere(1L, "Alpha", ecoleCasablancaPrivee(), List.of(DomaineCode.DEV), formation(1L, 13.0, false)),
                filiere(2L, "Beta", ecoleCasablancaPrivee(), List.of(DomaineCode.DEV), formation(2L, 13.0, false)),
                filiere(3L, "Gamma", ecoleCasablancaPrivee(), List.of(DomaineCode.CYBER), formation(3L, 13.0, true)),
                filiere(4L, "Delta", ecoleCasablancaPrivee(), List.of(DomaineCode.DATA), formation(4L, 16.0, false)));

        List<Long> ordreInitial = calculer(reponses(), filieres).stream().map(ScoreFiliere::filiereId).toList();
        List<FiliereReferenceDto> melangees = new ArrayList<>(filieres);
        Collections.reverse(melangees);
        List<Long> ordreInverse = calculer(reponses(), melangees).stream().map(ScoreFiliere::filiereId).toList();

        assertThat(ordreInverse).isEqualTo(ordreInitial);
        assertThat(ordreInitial).containsExactly(1L, 2L, 3L, 4L);
    }

    @Test
    void la_liste_vide_ou_nulle_renvoie_un_resultat_vide() {
        assertThat(MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(), List.of(), null)).isEmpty();
        assertThat(MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(), null, null)).isEmpty();
    }

    @Test
    void les_filieres_nulles_sont_ignorees() {
        FiliereReferenceDto valide = filiere(1L, "Valide", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 13.0, false));

        List<ScoreFiliere> resultats = calculer(reponses(), Arrays.asList(null, valide));

        assertThat(resultats).extracting(ScoreFiliere::filiereId).containsExactly(1L);
    }

    // --- Pondérations et explicabilité -------------------------------------

    @Test
    void les_criteres_exposent_phrases_contributions_et_score_coherents() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 13.5, false, "Mathématiques", "Physique", "Informatique"));

        ScoreFiliere ligne = calculer(reponses(), List.of(filiere)).get(0);
        List<CritereScore> criteres = ligne.criteres();

        assertThat(criteres).extracting(CritereScore::cle)
                .containsExactly("academique", "domaine", "contraintes", "objectifs", "alternance");
        assertThat(criteres).extracting(CritereScore::libelle).containsExactly(
                "Adéquation académique", "Affinité de domaine", "Contraintes",
                "Objectif professionnel", "Alternance");
        assertThat(criteres).extracting(CritereScore::poids).containsExactly(30, 25, 20, 15, 10);
        assertThat(criteres).extracting(CritereScore::poidsEffectif)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(BigDecimal.valueOf(30), BigDecimal.valueOf(25), BigDecimal.valueOf(20),
                        BigDecimal.valueOf(15), BigDecimal.valueOf(10));

        BigDecimal sommeContributions = BigDecimal.ZERO;
        for (CritereScore critere : criteres) {
            assertThat(critere.contribution()).as("contribution de %s", critere.cle())
                    .isEqualTo(contributionAttendue(critere));
            assertThat(critere.explication()).isNotBlank();
            sommeContributions = sommeContributions.add(BigDecimal.valueOf(critere.contribution()));
        }
        assertThat(ligne.score()).isEqualTo(scoreAttendu(criteres));
        assertThat(sommeContributions.intValue()).isBetween(ligne.score() - 3, ligne.score() + 3);

        assertThat(critere(criteres, "academique").explication())
                .contains("Ta moyenne de 14,20 dépasse le seuil de 13,50")
                .contains("Matières clés couvertes : 2/3");
        assertThat(critere(criteres, "domaine").explication())
                .contains("Développement").contains("préférence n°1");
        assertThat(critere(criteres, "contraintes").explication())
                .contains("Casablanca").contains("45 000 DH").contains("budget maximal de 60 000 DH");
        assertThat(critere(criteres, "objectifs").explication())
                .contains("correspond aux domaines de la filière").contains("Développement");
        assertThat(critere(criteres, "alternance").explication())
                .contains("Aucune formation de cette filière n'est proposée en alternance");
    }

    @Test
    void les_criteres_non_evalues_sont_documentes() {
        List<MoteurRecommandation.CritereNonEvaluable> nonEvaluables =
                MoteurRecommandation.criteresNonEvaluables();

        assertThat(nonEvaluables).extracting(MoteurRecommandation.CritereNonEvaluable::cle)
                .containsExactly("theoriePratique", "importanceStages", "apresDiplome", "international");
        assertThat(nonEvaluables).allSatisfy(critere ->
                assertThat(critere.raison()).isNotBlank());
    }

    @Test
    void les_poids_personnalises_sont_normalises_et_utilises_dans_le_score() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 13.5, false, "Mathématiques", "Physique", "Informatique"));

        ScoreFiliere ligne = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), poids(1, 2, 3, 4, 10)).get(0);

        assertThat(ligne.criteres()).extracting(CritereScore::poids).containsExactly(1, 2, 3, 4, 10);
        assertThat(ligne.criteres()).extracting(CritereScore::poidsEffectif)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(BigDecimal.valueOf(5), BigDecimal.valueOf(10), BigDecimal.valueOf(15),
                        BigDecimal.valueOf(20), BigDecimal.valueOf(50));
        assertThat(ligne.score()).isEqualTo(scoreAttendu(ligne.criteres()));
        int somme = ligne.criteres().stream().mapToInt(CritereScore::contribution).sum();
        assertThat(somme).isBetween(ligne.score() - 3, ligne.score() + 3);
    }

    @Test
    void une_ponderation_nulle_ou_absente_revient_aux_valeurs_par_defaut() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 13.5, false, "Mathématiques"));

        ScoreFiliere defaut = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), Ponderation.DEFAUTS).get(0);
        ScoreFiliere nulle = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), poids(0, 0, 0, 0, 0)).get(0);
        ScoreFiliere absente = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), null).get(0);

        assertThat(nulle).isEqualTo(defaut);
        assertThat(absente).isEqualTo(defaut);
        assertThat(nulle.criteres()).extracting(CritereScore::poids).containsExactly(30, 25, 20, 15, 10);
    }

    @Test
    void augmenter_le_poids_d_un_axe_ne_baisse_jamais_sa_contribution() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 13.5, true, "Mathématiques", "Physique", "Informatique"));
        String[] cles = {"academique", "domaine", "contraintes", "objectifs", "alternance"};
        int[] depart = {30, 25, 20, 15, 10};

        for (int axe = 0; axe < cles.length; axe++) {
            int precedent = -1;
            BigDecimal poidsEffectifPrecedent = null;
            for (int pas = 0; pas <= 3; pas++) {
                int[] poidsAxe = depart.clone();
                poidsAxe[axe] = Math.min(100, depart[axe] + pas * 10);
                Ponderation ponderation = poids(poidsAxe[0], poidsAxe[1], poidsAxe[2], poidsAxe[3], poidsAxe[4]);
                CritereScore c = critere(MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                        List.of(filiere), ponderation).get(0).criteres(), cles[axe]);

                assertThat(c.contribution()).as("%s pas %d", cles[axe], pas)
                        .isGreaterThanOrEqualTo(precedent);
                if (poidsEffectifPrecedent != null) {
                    assertThat(c.poidsEffectif()).as("%s pas %d", cles[axe], pas)
                            .isGreaterThanOrEqualTo(poidsEffectifPrecedent);
                }
                precedent = c.contribution();
                poidsEffectifPrecedent = c.poidsEffectif();
            }
        }
    }

    @Test
    void le_score_reste_borne_entre_0_et_100() {
        FiliereReferenceDto maximum = filiere(1L, "Maximum", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 14.0, true));
        FiliereReferenceDto minimum = filiere(2L, "Minimum", ecoleCasablancaPrivee(),
                List.of(DomaineCode.CYBER),
                formation(2L, 14.0, false));

        ScoreFiliere max = MOTEUR.calculer(
                ReponsesTestBuilder.depart()
                        .moyenne("20.00")
                        .matieresFortes(MatiereCode.MATHS)
                        .domainesPreferes(DomaineCode.DEV)
                        .domainesEviter()
                        .construire(),
                Optional.of(profil(true, "20.00")), Optional.empty(), List.of(maximum),
                Ponderation.DEFAUTS).get(0);
        ScoreFiliere min = MOTEUR.calculer(
                ReponsesTestBuilder.depart()
                        .domainesPreferes(DomaineCode.DEV)
                        .domainesEviter(DomaineCode.CYBER)
                        .construire(),
                Optional.empty(), Optional.empty(), List.of(minimum), poids(0, 100, 0, 0, 0)).get(0);

        assertThat(max.score()).isEqualTo(100);
        assertThat(max.admissible()).isTrue();
        assertThat(min.score()).isZero();
        assertThat(critere(min.criteres(), "academique").contribution()).isZero();
    }

    // --- Profil et relevé ---------------------------------------------------

    @Test
    void un_profil_complet_fournit_la_moyenne_utilisee() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 14.5, false));

        List<ScoreFiliere> avecProfil = MOTEUR.calculer(reponses(), Optional.of(profil(true, "17.00")),
                Optional.empty(), List.of(filiere), Ponderation.DEFAUTS);
        List<ScoreFiliere> sansProfil = MOTEUR.calculer(reponses(), Optional.empty(), Optional.empty(),
                List.of(filiere), Ponderation.DEFAUTS);

        ScoreFiliere utilisee = avecProfil.get(0);
        assertThat(utilisee.sousScoreAcademique()).isEqualTo(88);
        assertThat(utilisee.admissible()).isTrue();
        assertThat(critere(utilisee.criteres(), "academique").explication()).contains("17,00");
        assertThat(MoteurRecommandation.profilUtilise(Optional.of(profil(true, "17.00")))).isTrue();

        ScoreFiliere repli = sansProfil.get(0);
        assertThat(repli.sousScoreAcademique()).isEqualTo(76);
        assertThat(repli.admissible()).isFalse();
        assertThat(critere(repli.criteres(), "academique").explication()).contains("14,20");
        assertThat(MoteurRecommandation.profilUtilise(Optional.empty())).isFalse();
    }

    @Test
    void un_profil_incomplet_ou_sans_moyenne_retombe_sur_la_moyenne_declaree() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 14.5, false));

        ScoreFiliere incomplet = MOTEUR.calculer(reponses(), Optional.of(profil(false, "17.00")),
                Optional.empty(), List.of(filiere), Ponderation.DEFAUTS).get(0);
        ScoreFiliere sansMoyenne = MOTEUR.calculer(reponses(), Optional.of(profil(true, null)),
                Optional.empty(), List.of(filiere), Ponderation.DEFAUTS).get(0);

        assertThat(incomplet.sousScoreAcademique()).isEqualTo(76);
        assertThat(sansMoyenne.sousScoreAcademique()).isEqualTo(76);
        assertThat(critere(incomplet.criteres(), "academique").explication()).contains("14,20");
        assertThat(critere(sansMoyenne.criteres(), "academique").explication()).contains("14,20");
        assertThat(MoteurRecommandation.profilUtilise(Optional.of(profil(false, "17.00")))).isFalse();
        assertThat(MoteurRecommandation.profilUtilise(Optional.of(profil(true, null)))).isFalse();
        assertThat(MoteurRecommandation.profilUtilise(null)).isFalse();
    }

    @Test
    void un_profil_null_est_traite_comme_absent() {
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV), formation(1L, 13.0, false));

        List<ScoreFiliere> resultats = MOTEUR.calculer(reponses(), null, null, List.of(filiere),
                Ponderation.DEFAUTS);

        assertThat(resultats).hasSize(1);
        assertThat(critere(resultats.get(0).criteres(), "academique").explication()).contains("14,20");
    }

    @Test
    void les_matieres_du_releve_avec_note_au_moins_12_couvrent_les_matieres_cles() {
        ReponsesQuestionnaire reponses = ReponsesTestBuilder.depart()
                .matieresFortes(MatiereCode.SVT)
                .construire();
        FiliereReferenceDto filiere = filiere(1L, "Génie informatique", ecoleCasablancaPrivee(),
                List.of(DomaineCode.DEV),
                formation(1L, 14.0, false, "Mathématiques", "Physique", "Chimie"));
        ResumeAcademiqueDto avecPc = resume(
                matiere("PC", "Physique-Chimie", CategorieMatiereCode.PHYSIQUE_CHIMIE, "14"));
        ResumeAcademiqueDto pcFaible = resume(
                matiere("PC", "Physique-Chimie", CategorieMatiereCode.PHYSIQUE_CHIMIE, "11.99"));

        ScoreFiliere avecReleve = MOTEUR.calculer(reponses, Optional.empty(), Optional.of(avecPc),
                List.of(filiere), Ponderation.DEFAUTS).get(0);
        ScoreFiliere avecNoteFaible = MOTEUR.calculer(reponses, Optional.empty(), Optional.of(pcFaible),
                List.of(filiere), Ponderation.DEFAUTS).get(0);
        ScoreFiliere sansReleve = MOTEUR.calculer(reponses, Optional.empty(), Optional.empty(),
                List.of(filiere), Ponderation.DEFAUTS).get(0);

        // base 71 ; couverture 2/3 -> 0,75*71 + 25*(2/3) = 69,92 -> 70
        assertThat(avecReleve.sousScoreAcademique()).isEqualTo(70);
        assertThat(critere(avecReleve.criteres(), "academique").explication())
                .contains("Matières clés couvertes : 2/3");
        // sans couverture : 0,75*71 = 53,25 -> 53
        assertThat(avecNoteFaible.sousScoreAcademique()).isEqualTo(53);
        assertThat(sansReleve.sousScoreAcademique()).isEqualTo(53);
        assertThat(avecReleve.score()).isGreaterThan(sansReleve.score());
    }
}
