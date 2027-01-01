package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Projection de l'étudiant après le diplôme (collectée, non notée). */
public enum ApresDiplomeCode {

    EMPLOI("emploi"),
    ENTREPRENEURIAT("entrepreneuriat"),
    RECHERCHE("recherche"),
    POURSUITE_ETUDES("poursuite_etudes");

    private final String code;

    ApresDiplomeCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static ApresDiplomeCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (ApresDiplomeCode apres : values()) {
            if (apres.code.equals(normalisee)) {
                return apres;
            }
        }
        throw new IllegalArgumentException("Choix après diplôme inconnu : " + valeur);
    }
}
