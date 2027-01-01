package com.micro.service.recommendationservice.recommandation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Pondérations des cinq axes du score (US17).
 *
 * <p>Les valeurs saisies sont des entiers 0–100. Elles ne sont jamais utilisées
 * brutes dans le score : {@link #poidsEffectifs()} les normalise pour que leur
 * somme fasse 100. Une somme nulle revient aux pondérations par défaut.</p>
 */
public record Ponderation(int academique, int domaine, int contraintes, int objectifs, int alternance) {

    public static final Ponderation DEFAUTS = new Ponderation(30, 25, 20, 15, 10);

    private static final int ECHELLE_POIDS_EFFECTIFS = 4;
    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    public Ponderation {
        verifierBorne(academique, "academique");
        verifierBorne(domaine, "domaine");
        verifierBorne(contraintes, "contraintes");
        verifierBorne(objectifs, "objectifs");
        verifierBorne(alternance, "alternance");
    }

    public int somme() {
        return academique + domaine + contraintes + objectifs + alternance;
    }

    public boolean sommeNulle() {
        return somme() == 0;
    }

    /** Retourne les pondérations appliquées : les défauts si la somme est nulle. */
    public Ponderation ouDefauts() {
        return sommeNulle() ? DEFAUTS : this;
    }

    /**
     * Poids normalisés : {@code poids / Σpoids × 100}, arrondis à 4 décimales
     * ({@link RoundingMode#HALF_UP}). Une somme nulle réutilise les défauts.
     */
    public PoidsEffectifs poidsEffectifs() {
        Ponderation appliquee = ouDefauts();
        BigDecimal total = BigDecimal.valueOf(appliquee.somme());
        return new PoidsEffectifs(
                normaliser(appliquee.academique, total),
                normaliser(appliquee.domaine, total),
                normaliser(appliquee.contraintes, total),
                normaliser(appliquee.objectifs, total),
                normaliser(appliquee.alternance, total)
        );
    }

    private static BigDecimal normaliser(int poids, BigDecimal total) {
        return BigDecimal.valueOf(poids).multiply(CENT)
                .divide(total, ECHELLE_POIDS_EFFECTIFS, RoundingMode.HALF_UP);
    }

    private static void verifierBorne(int valeur, String nom) {
        if (valeur < 0 || valeur > 100) {
            throw new IllegalArgumentException("Le poids " + nom + " doit être compris entre 0 et 100");
        }
    }

    /** Poids effectifs normalisés, exprimés en pourcentage (somme ≈ 100). */
    public record PoidsEffectifs(
            BigDecimal academique,
            BigDecimal domaine,
            BigDecimal contraintes,
            BigDecimal objectifs,
            BigDecimal alternance
    ) {
        public PoidsEffectifs {
            Objects.requireNonNull(academique, "academique");
            Objects.requireNonNull(domaine, "domaine");
            Objects.requireNonNull(contraintes, "contraintes");
            Objects.requireNonNull(objectifs, "objectifs");
            Objects.requireNonNull(alternance, "alternance");
        }
    }
}
