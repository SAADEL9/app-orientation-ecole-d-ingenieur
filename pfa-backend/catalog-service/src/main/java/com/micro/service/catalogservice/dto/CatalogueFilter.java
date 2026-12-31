package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ParametreInvalideException;

import java.util.Locale;

/**
 * Critères de filtrage RF7, tous optionnels et combinés en ET.
 */
public record CatalogueFilter(
        StatutEcole statut,
        String ville,
        String nom,
        String filiere,
        Integer fraisMax,
        String niveau
) {

    /**
     * Construit un filtre à partir des paramètres HTTP : conversion du statut,
     * suppression des espaces superflus et validation des valeurs.
     */
    public static CatalogueFilter depuis(String statut, String ville, String filiere,
                                         Integer fraisMax, String niveau) {
        return depuis(statut, ville, null, filiere, fraisMax, niveau);
    }

    public static CatalogueFilter depuis(String statut, String ville, String nom, String filiere,
                                         Integer fraisMax, String niveau) {
        return new CatalogueFilter(
                parserStatut(statut),
                normaliser(ville),
                normaliser(nom),
                normaliser(filiere),
                validerFraisMax(fraisMax),
                normaliser(niveau)
        );
    }

    private static StatutEcole parserStatut(String valeur) {
        String statut = normaliser(valeur);
        if (statut == null) {
            return null;
        }
        try {
            return StatutEcole.valueOf(statut.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ParametreInvalideException(
                    "Statut invalide : valeurs acceptées PUBLIC ou PRIVE"
            );
        }
    }

    private static Integer validerFraisMax(Integer fraisMax) {
        if (fraisMax != null && fraisMax < 0) {
            throw new ParametreInvalideException(
                    "Le montant maximum des frais doit être supérieur ou égal à 0"
            );
        }
        return fraisMax;
    }

    private static String normaliser(String valeur) {
        if (valeur == null) {
            return null;
        }
        String nettoyee = valeur.trim();
        return nettoyee.isEmpty() ? null : nettoyee;
    }
}
