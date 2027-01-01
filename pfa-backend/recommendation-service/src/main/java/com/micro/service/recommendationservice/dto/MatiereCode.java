package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Matières fortes déclarées par l'étudiant (1 à 3). */
public enum MatiereCode {

    MATHS("maths"),
    PHYSIQUE("physique"),
    CHIMIE("chimie"),
    SVT("svt"),
    INFORMATIQUE("informatique"),
    SCIENCES_INGENIEUR("sciences_ingenieur"),
    LANGUES("langues");

    private final String code;

    MatiereCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static MatiereCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (MatiereCode matiere : values()) {
            if (matiere.code.equals(normalisee)) {
                return matiere;
            }
        }
        throw new IllegalArgumentException("Matière inconnue : " + valeur);
    }
}
