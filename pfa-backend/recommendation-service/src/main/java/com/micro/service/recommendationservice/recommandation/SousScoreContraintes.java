package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Sous-score de contraintes (ville, budget, type d'école) — 0–100.
 *
 * <p>{@code sousScore = round(0.4 × ville + 0.4 × budget + 0.2 × type)} avec :</p>
 * <ul>
 *   <li>ville : 100 si {@code partout} ou ville de l'école acceptée, sinon 0 ;</li>
 *   <li>budget : 100 si frais ≤ plafond (30 000 / 60 000 / 90 000 / ∞) ;
 *       sinon {@code 100 × max(0, 1 − (frais − plafond) / plafond)} ;
 *       budget non applicable → 100 ;</li>
 *   <li>type : 100 si {@code public}/{@code prive} correspond au statut ou si
 *       {@code les_deux}, sinon 30.</li>
 * </ul>
 */
public final class SousScoreContraintes {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal TRENTE = BigDecimal.valueOf(30);
    private static final BigDecimal PART_VILLE = new BigDecimal("0.4");
    private static final BigDecimal PART_BUDGET = new BigDecimal("0.4");
    private static final BigDecimal PART_TYPE = new BigDecimal("0.2");
    private static final int ECHELLE_CALCUL = 10;

    private SousScoreContraintes() {
    }

    public record Resultat(int score, String explication) {
    }

    public static Resultat calculer(EcoleDto ecole, ReponsesQuestionnaire reponses) {
        String villeEcole = ecole == null ? null : ecole.ville();
        List<VilleCode> villes = reponses.villes() == null ? List.of() : reponses.villes();

        BigDecimal scoreVille;
        String phraseVille;
        if (villes.contains(VilleCode.PARTOUT)) {
            scoreVille = CENT;
            phraseVille = GenerateurExplication.villePartout(villeEcole);
        } else if (villeAcceptee(villeEcole, villes)) {
            scoreVille = CENT;
            phraseVille = GenerateurExplication.villeAcceptee(villeEcole);
        } else {
            scoreVille = ZERO;
            phraseVille = GenerateurExplication.villeRefusee(villeEcole);
        }

        BudgetCode budget = reponses.budget();
        Integer frais = ecole == null ? null : ecole.fraisScolaire();
        BigDecimal scoreBudget;
        String phraseBudget;
        if (budget == null) {
            scoreBudget = CENT;
            phraseBudget = GenerateurExplication.budgetNonApplicable();
        } else if (budget == BudgetCode.PLUS_90K) {
            scoreBudget = CENT;
            phraseBudget = GenerateurExplication.budgetSansPlafond(frais);
        } else if (frais == null) {
            scoreBudget = CENT;
            phraseBudget = GenerateurExplication.budgetFraisInconnus();
        } else {
            int plafond = plafond(budget);
            if (frais <= plafond) {
                scoreBudget = CENT;
                phraseBudget = GenerateurExplication.budgetRespecte(frais, plafond);
            } else {
                BigDecimal depassement = BigDecimal.valueOf(frais - plafond);
                BigDecimal reste = BigDecimal.ONE.subtract(
                        depassement.divide(BigDecimal.valueOf(plafond), ECHELLE_CALCUL, RoundingMode.HALF_UP));
                if (reste.signum() < 0) {
                    reste = BigDecimal.ZERO;
                }
                scoreBudget = reste.multiply(CENT);
                phraseBudget = GenerateurExplication.budgetDepasse(frais, plafond);
            }
        }

        TypeEcoleCode souhait = reponses.typeEcole();
        StatutEcoleCode statut = ecole == null ? null : ecole.statut();
        BigDecimal scoreType;
        String phraseType;
        if (souhait == null) {
            scoreType = CENT;
            phraseType = GenerateurExplication.typeNonPrecise();
        } else if (souhait == TypeEcoleCode.LES_DEUX) {
            scoreType = CENT;
            phraseType = GenerateurExplication.typeLesDeux();
        } else if (typeCorrespond(souhait, statut)) {
            scoreType = CENT;
            phraseType = GenerateurExplication.typeConforme(souhait);
        } else {
            scoreType = TRENTE;
            phraseType = GenerateurExplication.typeDifferent(souhait, statut);
        }

        BigDecimal score = PART_VILLE.multiply(scoreVille)
                .add(PART_BUDGET.multiply(scoreBudget))
                .add(PART_TYPE.multiply(scoreType))
                .setScale(0, RoundingMode.HALF_UP);
        int arrondi = Math.max(0, Math.min(100, score.intValue()));
        String explication = String.join(" ", phraseVille, phraseBudget, phraseType);
        return new Resultat(arrondi, explication);
    }

    private static boolean villeAcceptee(String villeEcole, List<VilleCode> villes) {
        if (villeEcole == null || villeEcole.isBlank()) {
            return false;
        }
        String normalisee = normaliser(villeEcole);
        return villes.stream()
                .filter(v -> v != null && v != VilleCode.PARTOUT)
                .anyMatch(v -> normaliser(v.getCode()).equals(normalisee));
    }

    private static int plafond(BudgetCode budget) {
        return switch (budget) {
            case MOINS_30K -> 30_000;
            case DE_30K_A_60K -> 60_000;
            case DE_60K_A_90K -> 90_000;
            case PLUS_90K -> Integer.MAX_VALUE;
        };
    }

    private static boolean typeCorrespond(TypeEcoleCode souhait, StatutEcoleCode statut) {
        if (statut == null) {
            return false;
        }
        return (souhait == TypeEcoleCode.PUBLIC && statut == StatutEcoleCode.PUBLIC)
                || (souhait == TypeEcoleCode.PRIVE && statut == StatutEcoleCode.PRIVE);
    }

    private static String normaliser(String valeur) {
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT);
    }
}
