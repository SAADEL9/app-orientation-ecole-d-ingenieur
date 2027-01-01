package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Métier visé par l'étudiant après ses études. */
public enum MetierCode {

    DEVELOPPEUR("developpeur"),
    DATA_SCIENTIST("data_scientist"),
    CYBER("cyber"),
    RESEAUX("reseaux"),
    CIVIL("civil"),
    MECANIQUE("mecanique"),
    INDUSTRIEL("industriel"),
    ENERGIE("energie"),
    INCONNU("inconnu");

    private final String code;

    MetierCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static MetierCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (MetierCode metier : values()) {
            if (metier.code.equals(normalisee)) {
                return metier;
            }
        }
        throw new IllegalArgumentException("Métier inconnu : " + valeur);
    }
}
