package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Activités qui motivent l'étudiant (au moins une). */
public enum ActiviteCode {

    PROGRAMMER("programmer"),
    CONSTRUIRE("construire"),
    ANALYSER("analyser"),
    ORGANISER("organiser"),
    EXPERIMENTER("experimenter");

    private final String code;

    ActiviteCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static ActiviteCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (ActiviteCode activite : values()) {
            if (activite.code.equals(normalisee)) {
                return activite;
            }
        }
        throw new IllegalArgumentException("Activité inconnue : " + valeur);
    }
}
