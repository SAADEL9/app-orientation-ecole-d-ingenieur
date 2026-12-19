package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Filière du baccalauréat de l'étudiant. */
public enum TypeBacCode {

    SM_A("sm_a"),
    SM_B("sm_b"),
    PC("pc"),
    SVT("svt"),
    STE("ste"),
    STM("stm"),
    ECONOMIE("economie"),
    AUTRE("autre");

    private final String code;

    TypeBacCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static TypeBacCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (TypeBacCode type : values()) {
            if (type.code.equals(normalisee)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type de bac inconnu : " + valeur);
    }
}
