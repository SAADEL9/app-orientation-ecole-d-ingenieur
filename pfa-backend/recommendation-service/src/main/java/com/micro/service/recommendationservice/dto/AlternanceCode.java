package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Souhait d'alternance de l'étudiant. */
public enum AlternanceCode {

    OUI("oui"),
    NON("non"),
    PEU_IMPORTE("peu_importe");

    private final String code;

    AlternanceCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static AlternanceCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (AlternanceCode alternance : values()) {
            if (alternance.code.equals(normalisee)) {
                return alternance;
            }
        }
        throw new IllegalArgumentException("Souhait d'alternance inconnu : " + valeur);
    }
}
