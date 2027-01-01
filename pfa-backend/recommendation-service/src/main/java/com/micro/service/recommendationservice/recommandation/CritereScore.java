package com.micro.service.recommendationservice.recommandation;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Contribution explicable d'un axe au score final.
 *
 * @param cle clé stable de l'axe ({@code academique}, {@code domaine}, …)
 * @param libelle libellé français affiché à l'utilisateur
 * @param poids poids saisi (ou poids par défaut si la somme était nulle)
 * @param poidsEffectif poids normalisé en pourcentage
 * @param sousScore sous-score de l'axe, 0–100
 * @param contribution part arrondie du score final
 * @param explication phrase française justifiant le sous-score
 */
public record CritereScore(
        String cle,
        String libelle,
        int poids,
        BigDecimal poidsEffectif,
        int sousScore,
        int contribution,
        String explication
) {
    public CritereScore {
        Objects.requireNonNull(cle, "cle");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(poidsEffectif, "poidsEffectif");
        Objects.requireNonNull(explication, "explication");
    }
}
