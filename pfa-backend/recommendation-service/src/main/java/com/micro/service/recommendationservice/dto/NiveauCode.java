package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Niveau d'études actuel de l'étudiant au moment du questionnaire. */
public enum NiveauCode {

    DEUX_BAC("2bac"),
    BACHELIER("bachelier");

    private final String code;

    NiveauCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static NiveauCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (NiveauCode niveau : values()) {
            if (niveau.code.equals(normalisee)) {
                return niveau;
            }
        }
        throw new IllegalArgumentException("Niveau inconnu : " + valeur);
    }
}
