package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Type d'école souhaité par l'étudiant. */
public enum TypeEcoleCode {

    PUBLIC("public"),
    PRIVE("prive"),
    LES_DEUX("les_deux");

    private final String code;

    TypeEcoleCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static TypeEcoleCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (TypeEcoleCode type : values()) {
            if (type.code.equals(normalisee)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type d'école inconnu : " + valeur);
    }
}
