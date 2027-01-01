package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Villes acceptées par l'étudiant ou {@code partout}.
 *
 * <p>Les villes reprennent l'orthographe exacte du catalogue ; la
 * désérialisation tolère la casse et les accents manquants (Fes, fès…).</p>
 */
public enum VilleCode {

    CASABLANCA("Casablanca"),
    RABAT("Rabat"),
    MARRAKECH("Marrakech"),
    FES("Fès"),
    MEKNES("Meknès"),
    TANGER("Tanger"),
    AGADIR("Agadir"),
    OUJDA("Oujda"),
    KENITRA("Kénitra"),
    EL_JADIDA("El Jadida"),
    SETTAT("Settat"),
    PARTOUT("partout");

    private final String code;

    VilleCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static VilleCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = normaliser(valeur);
        for (VilleCode ville : values()) {
            if (normaliser(ville.code).equals(normalisee)) {
                return ville;
            }
        }
        throw new IllegalArgumentException("Ville inconnue : " + valeur);
    }

    private static String normaliser(String valeur) {
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT);
    }
}
