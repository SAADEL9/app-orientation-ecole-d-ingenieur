package com.micro.service.recommendationservice.client.dto;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/** Catégorie de matière exposée par le service profil. */
public enum CategorieMatiereCode {

    MATHEMATIQUES,
    PHYSIQUE_CHIMIE,
    SVT,
    SCIENCES_INGENIEUR,
    INFORMATIQUE,
    SCIENCES_AGRONOMIQUES,
    LANGUES,
    SCIENCES_HUMAINES,
    EDUCATION_ISLAMIQUE,
    EPS;

    @JsonCreator
    public static CategorieMatiereCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toUpperCase(Locale.ROOT);
        for (CategorieMatiereCode categorie : values()) {
            if (categorie.name().equals(normalisee)) {
                return categorie;
            }
        }
        throw new IllegalArgumentException("Catégorie de matière inconnue : " + valeur);
    }
}
